package com.lx.cross.common;

import java.lang.annotation.*;

/**
 * 权限注解 - 标记接口需要的权限标识
 * 对应 sys_menu 表的 perms 字段，如 "sys:role:list"
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {
    String value() default "";
    /** 所属模块名，仅用于Controller类级别标注 */
    String module() default "";
}
