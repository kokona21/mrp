package com.sxg.mrp.aop;

import cn.dev33.satoken.stp.StpUtil;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.aop.annotation.OperateLock;
import com.sxg.mrp.enums.OperateLockType;
import com.sxg.mrp.exception.OperateLockException;
import com.sxg.mrp.helper.OperateLockHelper;
import com.sxg.mrp.strategy.operate.OperateLockStrategy;
import com.sxg.mrp.utils.SpringElUtils;
import com.sxg.mrp.vo.OperateLockVO;
import com.sxg.mrp.web.user.vo.UserInfoVO;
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
 * <h1>操作锁切面，具体实现逻辑</h1>
 * <h2>1.具体实现</h2>
 * <p>1.1 相关类及其描述</p>
 * <table style="border-collapse: collapse; border: 1px solid #000;">
 *     <tr>
 *         <th align="center" style="border: 1px solid #000;">类</th>
 *         <th align="center" style="border: 1px solid #000;">类描述</th>
 *     </tr>
 *     <tr>
 *         <td align="center" style="border: 1px solid #000;">{@link OperateLock}</td>
 *         <td align="center" style="border: 1px solid #000;">注解类，用于标记需要操作锁的方法，同一类型的数据ID会被锁定</td>
 *     </tr>
 *     <tr>
 *         <td align="center" style="border: 1px solid #000;">{@link OperateLockAspect}</td>
 *         <td align="center" style="border: 1px solid #000;">操作锁切面，具体实现逻辑</td>
 *     </tr>
 *     <tr>
 *         <td align="center" style="border: 1px solid #000;">{@link OperateLockHelper}</td>
 *         <td align="center" style="border: 1px solid #000;">操作锁辅助类，主要用来操作redis,提供操作锁的获取和释放</td>
 *     </tr>
 * </table>
 * <p>1.2 注解：{@link OperateLock}参数说明</p>
 * <table style="border-collapse: collapse; border: 1px solid #000;">
 *     <tr>
 *         <th align="center" style="border: 1px solid #000;">参数名称</th>
 *         <th align="center" style="border: 1px solid #000;">参数描述</th>
 *     </tr>
 *     <tr>
 *         <td align="center" style="border: 1px solid #000;">{@link OperateLock#dataId()}</td>
 *         <td align="center" style="border: 1px solid #000;">数据ID,支持SpEL表达式, 解析到的数据必须为Long类型, 会以该数据为基础查询当前关联的主数据id，然后对主数据及其关联数据进行上锁</td>
 *     </tr>
 *     <tr>
 *         <td align="center" style="border: 1px solid #000;">{@link OperateLock#type()}</td>
 *         <td align="center" style="border: 1px solid #000;">操作锁类型 以该字段区分业务类型。详见{@link OperateLockType}。新增业务时在该枚举中添加业务类型，对应的业务类需要实现策略类，策略类详见：{@link OperateLockStrategy}</td>
 *     </tr>
 *     <tr>
*         <td align="center" style="border: 1px solid #000;">{@link OperateLock#stepName()}</td>
*         <td align="center" style="border: 1px solid #000;">步骤名称,用户后台当前步骤数据回显</td>
*     </tr>
 *     <tr>
 *         <td align="center" style="border: 1px solid #000;">{@link OperateLock#startStep()}</td>
 *         <td align="center" style="border: 1px solid #000;">是否是第一步。对应业务的第一步一定要将其设置为true</td>
 *     </tr>
 *     <tr>
 *         <td align="center" style="border: 1px solid #000;">{@link OperateLock#finalStep()}</td>
 *         <td align="center" style="border: 1px solid #000;">是否是最后一步。对应业务的最后一步一定要将其设置为true</td>
 *     </tr>
 * </table>
 * <p>1.3 操作锁策略类：{@link OperateLockStrategy},详细描述</p>
 * <p>
 *     所有需要执行操作锁的业务，都必须实现该接口，并在该接口中实现具体的操作锁逻辑。详细描述见：{@link OperateLockStrategy}
 * </p>
 * <p>1.4 切面类：{@link OperateLockAspect},详细描述</p>
 * <p>
 *     切面类，用于在方法执行前后进行操作锁的获取和释放。被{@link OperateLock}注解标记的方法，会在方法执行前后自动进行操作锁的逻辑，主要逻辑：<br />
 *     1.根据SpringEL表达式获取数据ID <br />
 *     2.根据数据id从对应的策略类获取到主数据id <br />
 *     3.根据主数据id获取到关联数据id列表 <br />
 *     4.根据主数据id和关联数据id列表，进行操作锁的获取和释放 <br />
 * </p>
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
        Long dataId = SpringElUtils.parseSpringEL(method, joinPoint.getArgs(), lock.dataId(), Long.class);
        OperateLockStrategy bizService = operateLockStrategyMap.get(operateLockType);
        if (bizService == null) {
            throw new CommonException("暂不支持该业务类型！");
        }
        Long mainLockId = bizService.getMainLockId(dataId);
        List<Long> relatedIdList = bizService.getRelatedLockIdList(mainLockId);
        boolean startStep = lock.startStep();
        if (!startStep) {
            boolean hasLock = operateLockHelper.hasLock(operateLockType, mainLockId, loginId);
            if (!hasLock) {
                throw new CommonException("当前操作已超时，请重新开始！");
            }
        }
        boolean locked = operateLockHelper.acquireLock(operateLockType, mainLockId, loginId, lock.stepName(), username, relatedIdList);
        if (!locked) {
            OperateLockVO operateLockVO = operateLockHelper.getLockDetail(mainLockId, operateLockType);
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
                operateLockHelper.releaseLock(mainLockId, operateLockType, loginId);
            }
            throw e;
        } finally {
            if (lock.finalStep()) {
                boolean releaseLock = operateLockHelper.releaseLock(mainLockId, operateLockType, loginId);
                log.info("执行操作锁释放，业务数据：{}, 业务类型：{}， loginId: {}, releaseLock: {}", mainLockId, operateLockType.getBusinessName(), loginId, releaseLock);
            }
        }
    }

}
