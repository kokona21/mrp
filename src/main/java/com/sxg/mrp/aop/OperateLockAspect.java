package com.sxg.mrp.aop;

import cn.dev33.satoken.stp.StpUtil;
import com.sxg.mrp.aop.annotation.OperateLock;
import com.sxg.mrp.exception.OperateLockException;
import com.sxg.mrp.helper.OperateLockHelper;
import com.sxg.mrp.utils.SpringElUtils;
import com.sxg.mrp.vo.OperateLockVO;
import com.sxg.mrp.web.user.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2025/11/10 14:15
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperateLockAspect {

    private final OperateLockHelper operateLockHelper;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Around(value = "@annotation(lock)", argNames = "joinPoint, lock")
    public Object around(ProceedingJoinPoint joinPoint, OperateLock lock) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Long loginId = StpUtil.getLoginId(-1L);
        String username;
        if (loginId == -1L) {
            username = "匿名用户";
        } else {
            username = ((UserInfoVO) StpUtil.getSession().get("userInfo")).getUsername();
        }
        String prefix = "operate:lock:" + (StringUtils.isBlank(lock.businessName()) ? "common" : lock.businessName());
        String dateId = SpringElUtils.parseSpringEL(method, joinPoint.getArgs(), lock.dataId());
        String lockKey = prefix + ":" + dateId;
        boolean locked = operateLockHelper.acquireLock(lockKey, loginId, dateId, lock.stepName(), username);
        if (!locked) {
            Map<Object, Object> lockDetail = operateLockHelper.getLockDetail(lockKey);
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
            throw new OperateLockException("当前数据已被" + ownerName + "在" + DATE_TIME_FORMATTER.format(startOperateTime) + "操作锁定!", operateLockVO);
        }
        try {
            return joinPoint.proceed();
        } finally {
            if (lock.finalStep()) {
                boolean releaseLock = operateLockHelper.releaseLock(lockKey, loginId);
                log.info("执行操作锁释放，lockKey: {}, loginId: {}, releaseLock: {}", lockKey, loginId, releaseLock);
            }
        }
    }

}
