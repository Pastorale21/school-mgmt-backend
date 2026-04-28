package com.school.mgmt.common.annotation;

import com.school.mgmt.enums.Role;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色访问控制注解。
 *
 * 用法:
 *   - 方法级:@RequiresRole(Role.TEACHER) 单方法限教师
 *   - 类级:@RequiresRole(Role.ADMIN) 整个 Controller 都限管理员
 *   - 多角色:@RequiresRole({Role.TEACHER, Role.ADMIN}) 数组语义为 OR(任一匹配即放行)
 *
 * 方法级覆盖类级:同时存在时取方法级。
 *
 * 由 RoleCheckAspect 在 @Around 中处理。未通过抛 BusinessException(FORBIDDEN/1004)。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresRole {

    Role[] value();
}
