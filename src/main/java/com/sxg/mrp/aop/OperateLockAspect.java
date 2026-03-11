package com.sxg.mrp.aop;

import cn.dev33.satoken.stp.StpUtil;
import com.sxg.mrp.aop.annotation.OperateLock;
import com.sxg.mrp.enums.OperateLockType;
import com.sxg.mrp.exception.OperateLockException;
import com.sxg.mrp.helper.OperateLockHelper;
import com.sxg.mrp.strategy.operate.OperateLockStrategy;
import com.sxg.mrp.utils.SpringElUtils;
import com.sxg.mrp.vo.OperateLockVO;
import com.sxg.mrp.web.user.UserInfoVO;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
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

    @Resource
    private ApplicationContext applicationContext;

    private final Map<OperateLockType, OperateLockStrategy> operateLockStrategyMap = new HashMap<>(OperateLockType.values().length);

    @EventListener(ApplicationReadyEvent.class)
    public void initStrategy() {
        OperateLockType[] values = OperateLockType.values();
        for (OperateLockType value : values) {
            Class<? extends OperateLockStrategy> bizServiceClass = value.getBizServiceClass();
            if (bizServiceClass == null) {
                continue;
            }
            OperateLockStrategy strategy = applicationContext.getBean(bizServiceClass);
            operateLockStrategyMap.put(value, strategy);
        }
    }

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
        OperateLockType operateLockType = lock.type();
        String prefix = "operate:lock:" + operateLockType.getBusinessKey();
        Long dateId = SpringElUtils.parseSpringEL(method, joinPoint.getArgs(), lock.dataId(), Long.class);
        OperateLockStrategy bizService = operateLockStrategyMap.get(operateLockType);
        Long mainLockId = bizService.getMainLockId(dateId);
        List<Long> relatedIdList = bizService.getRelatedLockIdList(mainLockId);
        String lockKey = prefix + ":" + mainLockId;
        boolean startStep = lock.startStep();
        boolean locked;
        if (startStep) {
            locked = operateLockHelper.acquireLock(lockKey, loginId, String.valueOf(dateId), lock.stepName(), username);
        } else {
            locked = operateLockHelper.stepLock(lockKey, loginId, String.valueOf(dateId), username);
        }
        if (!locked) {
            OperateLockVO operateLockVO = operateLockHelper.getLockDetail(lockKey);
            if (operateLockVO != null) {
                throw new OperateLockException("当前数据已被" + operateLockVO.getOwner() + "在" + DATE_TIME_FORMATTER.format(operateLockVO.getStartTime()) + "操作锁定!", operateLockVO);
            }
            throw new OperateLockException("当前操作已超时或被管理员释放，请重新开始操作", null);
        }
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            if (startStep) {
                //只有第一步出现异常才释放锁，其他步骤可能会存在重试的情况，考虑到存在调整后重新操作的情况，故此不释放锁
                operateLockHelper.forceReleaseLock(lockKey);
            }
            throw e;
        } finally {
            if (lock.finalStep()) {
                boolean releaseLock = operateLockHelper.releaseLock(lockKey, loginId);
                log.info("执行操作锁释放，lockKey: {}, loginId: {}, releaseLock: {}", lockKey, loginId, releaseLock);
            }
        }
    }

}
