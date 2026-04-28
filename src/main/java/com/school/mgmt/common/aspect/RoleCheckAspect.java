package com.school.mgmt.common.aspect;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.context.UserContext;
import com.school.mgmt.enums.Role;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * @RequiresRole 角色守卫切面。
 *
 * 切点:任何方法或类被 @RequiresRole 标注时拦截。方法级注解优先于类级。
 *
 * 流程:
 *   1. 从 UserContext 取角色字符串,转 Role 枚举(失败 → 1002 TOKEN_INVALID)
 *   2. 注解 value() 数组语义为 OR,任一匹配即 proceed
 *   3. 全部不匹配 → 1004 FORBIDDEN
 *
 * 与 UserContext.requireRole(String) 单角色检查共存。新代码优先用 @RequiresRole 注解(声明式、
 * 支持多角色 OR、可挂在类上一刀切),旧 Service 里的 UserContext.requireRole(...) 调用保留不动,
 * 避免大范围改动现有学生模块代码。
 */
@Aspect
@Component
public class RoleCheckAspect {

    @Around("@annotation(com.school.mgmt.common.annotation.RequiresRole) "
            + "|| @within(com.school.mgmt.common.annotation.RequiresRole)")
    public Object checkRole(ProceedingJoinPoint pjp) throws Throwable {
        Method method = ((MethodSignature) pjp.getSignature()).getMethod();

        // 方法级注解优先;否则取声明类上的(类级)
        RequiresRole annotation = method.getAnnotation(RequiresRole.class);
        if (annotation == null) {
            annotation = method.getDeclaringClass().getAnnotation(RequiresRole.class);
        }
        if (annotation == null) {
            // 切点已经选中,理论不会到这。兜底直接放行,不阻塞业务。
            return pjp.proceed();
        }

        Role current = Role.fromCode(UserContext.getRole());
        if (current == null) {
            // UserContext 里没角色 = JwtInterceptor 没填值 = 没登录(理论上拦截器先拦)
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }

        for (Role allowed : annotation.value()) {
            if (allowed == current) {
                return pjp.proceed();
            }
        }
        throw new BusinessException(ResultCode.FORBIDDEN);
    }
}
