package com.sxg.mrp.helper;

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
import java.util.Collections;
import java.util.Map;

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
     * -- ARGV[4]: step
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
     * 步骤锁续租 用于中间步骤
     * @param lockKey 锁key
     * @param userId 用户id
     * @param stepName 步骤名称
     * @param clientId 用户名称
     * @return 是否续租成功
     */
    public boolean stepLock(String lockKey, Long userId, String stepName, String clientId) {
        Long result = stringRedisTemplate.execute(new DefaultRedisScript<>(LOCK_STEP_LUA, Long.class), Collections.singletonList(lockKey), String.valueOf(userId), String.valueOf(LOCK_TTL_SECONDS), stepName, clientId);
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
