package com.sxg.mrp.helper;

import com.sxg.mrp.enums.OperateLockType;
import com.sxg.mrp.vo.OperateLockVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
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

    private static final String LUA_SCRIPT = """
            -- =========================
            -- 复合资源加锁脚本
            -- =========================
            -- KEYS[1]: 会话详情key
            -- KEYS[2]: 会话资源集合key
            -- ARGV[1]: sessionId：会话详情key
            -- ARGV[2]: owner：用户id
            -- ARGV[3]: ownerName：用户名
            -- ARGV[4]: bizId：业务数据id
            -- ARGV[5]: relatedIdsCsv：关联数据id，多个用逗号分隔
            -- ARGV[6]: ttlSeconds：锁有效期，秒
            -- ARGV[7]: step：步骤名称
            -- ARGV[8...n]: resource keys：资源key集合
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
                    'sessionId', sessionId,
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
                    'sessionId', sessionId,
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

    private static final String RELEASE_SCRIPT = """
            -- =========================
            -- 正常释放脚本（仅 owner 可释放）
            -- =========================
            -- KEYS[1]: session key, e.g. lock:session:biz:1001
            -- KEYS[2]: session resources set key, e.g. lock:session:resources:biz:1001
            -- ARGV[1]: currentUserId
            -- return:
            --   1      -> 释放成功
            --   0      -> session 不存在
            --  -1      -> 非 owner，不允许释放
            local sessionKey = KEYS[1]
            local sessionResourcesKey = KEYS[2]
            local currentUserId = ARGV[1]
            -- 1. 检查 session 是否存在
            if redis.call('EXISTS', sessionKey) == 0 then
                return 0
            end
            -- 2. 校验 owner
            local owner = redis.call('HGET', sessionKey, 'owner')
            if not owner then
                return 0
            end
            if owner ~= currentUserId then
                return -1
            end
            -- 3. 取当前 sessionId
            local sessionId = redis.call('HGET', sessionKey, 'sessionId')
            if not sessionId then
                -- session 数据异常，也按不存在处理
                return 0
            end
            -- 4. 读取所有关联资源 key
            local resourceKeys = redis.call('SMEMBERS', sessionResourcesKey)
            -- 5. 删除属于当前 sessionId 的资源索引
            for i = 1, #resourceKeys do
                local resourceKey = resourceKeys[i]
                local holderSessionId = redis.call('GET', resourceKey)
                -- 只删除当前 session 仍持有的资源，避免误删
                if holderSessionId == sessionId then
                    redis.call('DEL', resourceKey)
                end
            end
            -- 6. 删除资源集合 key
            redis.call('DEL', sessionResourcesKey)
            -- 7. 删除 session 详情 key
            redis.call('DEL', sessionKey)
            return 1
            """;

    private static final String FORCE_RELEASE_SCRIPT = """
            -- =========================
            -- 管理员强制释放脚本
            -- =========================
            -- KEYS[1]: session key, e.g. lock:session:biz:1001
            -- KEYS[2]: session resources set key, e.g. lock:session:resources:biz:1001
            -- return:
            --   1              -> 强制释放成功
            --   0              -> session 不存在
            local sessionKey = KEYS[1]
            local sessionResourcesKey = KEYS[2]
            -- 1. 检查 session 是否存在
            if redis.call('EXISTS', sessionKey) == 0 then
                return 0
            end
            -- 2. 读取 sessionId 和 owner，便于返回给调用方做日志
            local sessionId = redis.call('HGET', sessionKey, 'sessionId')
            local owner = redis.call('HGET', sessionKey, 'owner')
            if not sessionId then
                return 0
            end
            if not owner then
                owner = ""
            end
            -- 3. 读取所有关联资源 key
            local resourceKeys = redis.call('SMEMBERS', sessionResourcesKey)
            -- 4. 删除属于当前 sessionId 的资源索引
            for i = 1, #resourceKeys do
                local resourceKey = resourceKeys[i]
                local holderSessionId = redis.call('GET', resourceKey)
            
                if holderSessionId == sessionId then
                    redis.call('DEL', resourceKey)
                end
            end
            -- 5. 删除资源集合 key
            redis.call('DEL', sessionResourcesKey)
            -- 6. 删除 session 详情 key
            redis.call('DEL', sessionKey)
            return 1
            """;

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
        String sessionKey = this.getSessionKey(lockType, dataId);
        //资源占用
        String relatedKeyPrefix = "operate:lock:" + lockType.getBusinessKey() + ":related:";
        //会话占用了哪些资源
        String sessionResourcesKey = this.getSessionResourceKey(lockType, dataId);
        // 构建资源key集合
        if (relatedIds == null || relatedIds.isEmpty()) {
            relatedIds = new ArrayList<>();
        }
        relatedIds = relatedIds.stream().distinct().toList();
        List<String> relatedKeys = new ArrayList<>(relatedIds.size());
        for (Long relatedId : relatedIds) {
            relatedKeys.add(relatedKeyPrefix + relatedId);
        }
        String relatedIdsCsv = relatedIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        List<String> args = new ArrayList<>(relatedKeys.size() + 7);
        args.add(sessionKey);
        args.add(String.valueOf(userId));
        args.add(ownerName);
        args.add(String.valueOf(dataId));
        args.add(relatedIdsCsv);
        args.add(String.valueOf(LOCK_TTL_SECONDS));
        args.add(stepName);
        args.addAll(relatedKeys);
        Long result = stringRedisTemplate.execute(new DefaultRedisScript<>(LUA_SCRIPT, Long.class), List.of(sessionKey, sessionResourcesKey), args.toArray());
        return result > 0;
    }

    /**
     * 获取锁详情
     * @param dataId 业务数据id
      * @param lockType 锁类型
     * @return 锁详情
     */
    public OperateLockVO getLockDetail(Long dataId, OperateLockType lockType) {
        Map<Object, Object> lockDetail = stringRedisTemplate.opsForHash().entries(this.getSessionKey(lockType, dataId));
        if (lockDetail.isEmpty()) {
            return null;
        }
        Object ownerNameObj = lockDetail.get("ownerName");
        Object stepObj = lockDetail.get("step");
        Object startAtObj = lockDetail.get("startAt");
        Object lastTouchAtObj = lockDetail.get("lastTouchAt");
        Object expireAtObj = lockDetail.get("expireAt");
        if (ownerNameObj == null || stepObj == null || startAtObj == null || lastTouchAtObj == null || expireAtObj == null) {
            return null;
        }
        String ownerName = ownerNameObj.toString();
        OperateLockVO operateLockVO = new OperateLockVO();
        operateLockVO.setOwner(ownerName);
        operateLockVO.setStep(stepObj.toString());
        long startTimestamp = Long.parseLong(startAtObj.toString());
        long lastOperateTimestamp = Long.parseLong(lastTouchAtObj.toString());
        long expireTimestamp = Long.parseLong(expireAtObj.toString());
        LocalDateTime startOperateTime = LocalDateTime.ofInstant(Instant.ofEpochSecond(startTimestamp), ZoneId.systemDefault());
        operateLockVO.setStartTime(startOperateTime);
        operateLockVO.setLastOperateTime(LocalDateTime.ofInstant(Instant.ofEpochSecond(lastOperateTimestamp), ZoneId.systemDefault()));
        operateLockVO.setExpireTime(LocalDateTime.ofInstant(Instant.ofEpochSecond(expireTimestamp), ZoneId.systemDefault()));
        return operateLockVO;
    }

    /**
     * 释放操作锁
      * @param dataId 业务数据id
     * @param userId 用户id
     * @return 是否释放成功
     */
    public boolean releaseLock(Long dataId, OperateLockType lockType, Long userId) {
        //会话详情
        String sessionKey = this.getSessionKey(lockType, dataId);
        //会话占用了哪些资源
        String sessionResourcesKey = this.getSessionResourceKey(lockType, dataId);
        Long result = stringRedisTemplate.execute(new DefaultRedisScript<>(RELEASE_SCRIPT, Long.class), List.of(sessionKey, sessionResourcesKey), String.valueOf(userId));
        return result > 0;
    }

    /**
     * 是否持有锁
      * @param operateLockType 锁类型
      * @param mainLockId 主锁id
      * @param loginId 登录id
     * @return 是否持有锁
     */
    public boolean hasLock(OperateLockType operateLockType, Long mainLockId, Long loginId) {
        String sessionKey = this.getSessionKey(operateLockType, mainLockId);
        Object owner = stringRedisTemplate.opsForHash().get(sessionKey, "owner");
        return owner != null && StringUtils.equals(String.valueOf(loginId), owner.toString());
    }

    /**
     * 强制释放锁
      * @param dataId 业务数据id
      * @param lockType 锁类型
     * @return 是否释放成功
     */
    public boolean forceReleaseLock(Long dataId, OperateLockType lockType) {
        String sessionKey = this.getSessionKey(lockType, dataId);
        String sessionResourcesKey = this.getSessionResourceKey(lockType, dataId);
        Long result = stringRedisTemplate.execute(new DefaultRedisScript<>(FORCE_RELEASE_SCRIPT, Long.class), List.of(sessionKey, sessionResourcesKey));
        return result > 0;
    }

    private String getSessionKey(OperateLockType lockType, Long dataId) {
        return "operate:lock:" + lockType.getBusinessKey() + ":" + dataId;
    }

    private String getSessionResourceKey(OperateLockType lockType, Long dataId) {
        return "operate:lock:" + lockType.getBusinessKey() + ":resource:" + dataId;
    }
}
