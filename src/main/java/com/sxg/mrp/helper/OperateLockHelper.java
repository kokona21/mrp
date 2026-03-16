package com.sxg.mrp.helper;

import com.sxg.mrp.enums.OperateLockType;
import com.sxg.mrp.vo.OperateLockVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author: jisai
 * @date: 2025/11/10 14:20
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperateLockHelper {

    private final StringRedisTemplate stringRedisTemplate;

    private static final Long LOCK_TTL_SECONDS = Duration.ofMinutes(20).getSeconds();

    /**
     * -- KEYS[1]: 锁key
     * -- ARGV[1]: 当前用户ID
     * -- ARGV[2]: 业务数据ID
     * -- ARGV[3]: TTL，秒
     * -- ARGV[4]: step 步骤名称
     * -- ARGV[5]: ownerName
     * 大致逻辑：根据锁key获取锁信息，如果不存在则创建锁；如果存在且owner是当前用户，则重入+1；否则获取锁失败
     */
    private static final String LOCK_START_LUA = """
            local ttl = tonumber(ARGV[3])
            local nowData = redis.call('TIME')
            local nowSec = tonumber(nowData[1])
            local expireAt = nowSec + ttl
            local owner = redis.call('HGET', KEYS[1], 'owner')
            if not owner then
                redis.call('HSET', KEYS[1],
                    'owner', ARGV[1],
                    'ownerName', ARGV[5],
                    'bizId', ARGV[2],
                    'startAt', nowSec,
                    'lastTouchAt', nowSec,
                    'expireAt', expireAt,
                    'reentry', 1,
                    'step', ARGV[4]
                )
                redis.call('EXPIRE', KEYS[1], ttl)
                return 1
            elseif owner == ARGV[1] then
                local reentry = redis.call('HGET', KEYS[1], 'reentry')
                if not reentry then
                    reentry = 0
                else
                    reentry = tonumber(reentry)
                end
                reentry = reentry + 1
                redis.call('HSET', KEYS[1],
                    'lastTouchAt', nowSec,
                    'expireAt', expireAt,
                    'reentry', reentry,
                    'step', ARGV[4],
                    'ownerName', ARGV[5]
                )
                redis.call('EXPIRE', KEYS[1], ttl)
                return reentry
            else
                return 0
            end
            """;
    /**
     * -- KEYS[1]: 锁key
     * -- ARGV[1]: 当前用户ID
     * 大致逻辑：根据锁key获取锁信息，如果owner是当前用户，则删除锁；否则释放锁失败
     */
    private static final String UNLOCK_LUA = """
            local owner = redis.call('HGET', KEYS[1], 'owner')
            if owner == ARGV[1] then
                return redis.call('DEL', KEYS[1])
            else
                return 0
            end
            """;

    /**
     * -- KEYS[1]: 锁key
     * -- ARGV[1]: 当前用户ID
     * -- ARGV[2]: 业务数据ID
     * -- ARGV[3]: TTL，秒
     * -- ARGV[4]: step
     * -- ARGV[5]: ownerName
     * 锁步骤续租脚本，用于在持有锁的情况下续租锁的有效期
     * 主要逻辑：只有当前用户持有锁时，才允许续租并更新锁的相关信息
     */
    private static final String LOCK_STEP_LUA = """
            local ttl = tonumber(ARGV[3])
            local nowData = redis.call('TIME')
            local nowSec = tonumber(nowData[1])
            local expireAt = nowSec + ttl
            
            local owner = redis.call('HGET', KEYS[1], 'owner')
            if not owner then
                return -1
            elseif owner == ARGV[1] then
                local reentry = redis.call('HGET', KEYS[1], 'reentry')
                if not reentry then
                    reentry = 0
                else
                    reentry = tonumber(reentry)
                end
                reentry = reentry + 1
                redis.call('HSET', KEYS[1],
                    'lastTouchAt', nowSec,
                    'expireAt', expireAt,
                    'reentry', reentry,
                    'step', ARGV[4],
                    'ownerName', ARGV[5]
                )
                redis.call('EXPIRE', KEYS[1], ttl)
                return reentry
            else
                -- 有锁但不是当前用户
                return 0
            end
            """;

    private static final String LUA_SCRIPT = """
            -- =========================
            -- 复合资源加锁脚本
            -- =========================
            -- KEYS[1]: 会话详情key
            -- KEYS[2]: 会话资源集合key
            --
            -- ARGV[1]: sessionId：会话详情key
            -- ARGV[2]: owner：用户id
            -- ARGV[3]: ownerName：用户名
            -- ARGV[4]: bizId：业务数据id
            -- ARGV[5]: relatedIdsCsv：关联数据id，多个用逗号分隔
            -- ARGV[6]: ttlSeconds：锁有效期，秒
            -- ARGV[7]: step：步骤名称
            -- ARGV[8...n]: resource keys：资源key集合
            --
            -- return:
            --   0  -> failed
            --  >0  -> success
            
            local sessionKey = KEYS[1]
            local sessionResourcesKey = KEYS[2]
            
            -- 当前会话的key与sessionKey一致
            local sessionId = ARGV[1]
            local owner = ARGV[2]
            local ownerName = ARGV[3]
            local bizId = ARGV[4]
            local relatedIdsCsv = ARGV[5]
            local ttl = tonumber(ARGV[6])
            local step = ARGV[7]
            
            local nowData = redis.call('TIME')
            local nowSec = tonumber(nowData[1])
            local expireAt = nowSec + ttl
            
            -- 1. 先检查业务数据资源是否被占用
            local holderOwner = redis.call('HGET', sessionKey, 'owner')
            if holderOwner and holderOwner ~= owner then
                -- 业务数据资源被其他 session 占用 直接失败
                return 0
            end
            
            -- 2. 再检查所有关联资源是否被其他 session 占用
            for i = 8, #ARGV do
                local resourceKey = ARGV[i]
                local holderSessionId = redis.call('GET', resourceKey)
                if holderSessionId and holderSessionId ~= sessionId then
                    -- 任一资源被其他 session 占用，直接失败
                    return 0
                end
            end
            -- 3. 所有资源检查通过后，统一写入/续期资源占用
            for i = 8, #ARGV do
                local resourceKey = ARGV[i]
            
                -- 资源占用：resource -> sessionId
                redis.call('SET', resourceKey, sessionId, 'EX', ttl)
            
                -- 记录该 session 占用了哪些资源
                redis.call('SADD', sessionResourcesKey, resourceKey)
            end
            
            -- sessionResourcesKey 也设置过期时间
            redis.call('EXPIRE', sessionResourcesKey, ttl)
            
            -- 4. 更新会话详情
            local reentry = redis.call('HGET', sessionKey, 'reentry')
            if not reentry then
                -- 第一次创建
                reentry = 1
                redis.call('HSET', sessionKey,
                    'owner', owner,
                    'ownerName', ownerName,
                    'bizId', bizId,
                    'relatedIds', relatedIdsCsv,
                    'startAt', nowSec,
                    'lastTouchAt', nowSec,
                    'expireAt', expireAt,
                    'step', step,
                    'reentry', reentry
                )
            else
                -- 当前 session 重入/续租
                reentry = tonumber(reentry) + 1
                redis.call('HSET', sessionKey,
                    'owner', owner,
                    'ownerName', ownerName,
                    'bizId', bizId,
                    'relatedIds', relatedIdsCsv,
                    'lastTouchAt', nowSec,
                    'expireAt', expireAt,
                    'step', step,
                    'reentry', reentry
                )
            end
            
            redis.call('EXPIRE', sessionKey, ttl)
            
            return reentry
            """;

    /**
     * 尝试获取操作锁 用于开始步骤
     * @param lockKey key
     * @param userId 用户id
     * @param dataId 业务数据id
     * @param stepName 步骤名称
     * @param ownerName 用户名称
     * @return 是否获取成功
     */
    public boolean acquireLock(String lockKey, Long userId, String dataId, String stepName, String ownerName) {
        Long result = stringRedisTemplate.execute(new DefaultRedisScript<>(LOCK_START_LUA, Long.class), Collections.singletonList(lockKey), String.valueOf(userId), dataId, String.valueOf(LOCK_TTL_SECONDS), stepName, ownerName);
        return result > 0;
    }

    /**
     * 尝试获取操作锁 考虑到第一步可能存在很多切换选项，不能把新加锁和重入分开
     * @param lockType 锁类型
     * @param dataId 业务数据id
     * @param userId 用户id
     * @param stepName 步骤名称
     * @param ownerName 用户名称
     * @param relatedIds 关联数据id
     * @return 是否获取成功
     */
    public boolean acquireLock(OperateLockType lockType, Long dataId, Long userId, String stepName, String ownerName, List<Long> relatedIds) {
        //会话详情
        String sessionKey = "operate:lock:" + lockType.getBusinessKey() + ":" + dataId;
        //资源占用
        String relatedKeyPrefix = "operate:lock:" + lockType.getBusinessKey() + ":related:";
        //会话占用了哪些资源
        String resourceKey = "operate:lock:" + lockType.getBusinessKey() + ":resource:" + dataId;
        // 构建资源key集合
        List<String> relatedKeys = new ArrayList<>(relatedIds.size());
        for (Long relatedId : relatedIds) {
            relatedKeys.add(relatedKeyPrefix + relatedId);
        }
        String relatedIdsCsv = relatedIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        Long result = stringRedisTemplate.execute(new DefaultRedisScript<>(LUA_SCRIPT, Long.class), List.of(sessionKey, resourceKey), sessionKey, String.valueOf(userId), ownerName, dataId, relatedIdsCsv, String.valueOf(LOCK_TTL_SECONDS), stepName, relatedKeys);
        return result > 0;
    }

    /**
     * 步骤锁续租 用于中间步骤
     * @param lockKey 锁key
     * @param userId 用户id
     * @param stepName 步骤名称
     * @param username 用户名称
     * @return 是否续租成功
     */
    public boolean stepLock(String lockKey, Long userId, String stepName, String username) {
        Long result = stringRedisTemplate.execute(new DefaultRedisScript<>(LOCK_STEP_LUA, Long.class), Collections.singletonList(lockKey), String.valueOf(userId), String.valueOf(LOCK_TTL_SECONDS), stepName, username);
        return result > 0;
    }

    /**
     * 获取锁详情
     * @param key 锁key
     * @return 锁详情
     */
    public OperateLockVO getLockDetail(String key) {
        Map<Object, Object> lockDetail = stringRedisTemplate.opsForHash().entries(key);
        if (lockDetail.isEmpty()) {
            return null;
        }
        String ownerName = lockDetail.get("ownerName").toString();
        OperateLockVO operateLockVO = new OperateLockVO();
        operateLockVO.setOwner(ownerName);
        operateLockVO.setStep(lockDetail.get("step").toString());
        long startTimestamp = Long.parseLong(lockDetail.get("startAt").toString());
        long lastOperateTimestamp = Long.parseLong(lockDetail.get("lastTouchAt").toString());
        long expireTimestamp = Long.parseLong(lockDetail.get("expireAt").toString());
        LocalDateTime startOperateTime = LocalDateTime.ofInstant(Instant.ofEpochSecond(startTimestamp), ZoneId.systemDefault());
        operateLockVO.setStartTime(startOperateTime);
        operateLockVO.setLastOperateTime(LocalDateTime.ofInstant(Instant.ofEpochSecond(lastOperateTimestamp), ZoneId.systemDefault()));
        operateLockVO.setExpireTime(LocalDateTime.ofInstant(Instant.ofEpochSecond(expireTimestamp), ZoneId.systemDefault()));
        return operateLockVO;
    }

    /**
     * 释放操作锁
     * @param lockKey 锁key
     * @param userId 用户id
     * @return 是否释放成功
     */
    public boolean releaseLock(String lockKey, Long userId) {
        Long result = stringRedisTemplate.execute(new DefaultRedisScript<>(UNLOCK_LUA, Long.class), Collections.singletonList(lockKey), userId);
        return result > 0;
    }

    /**
     * 强制释放锁
     * @param lockKey 锁key
     * @return 是否释放成功
     */
    public boolean forceReleaseLock(String lockKey) {
        return stringRedisTemplate.delete(lockKey);
    }

}
