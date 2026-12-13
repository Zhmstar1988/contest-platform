package com.contest.common.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {
    String module() default "";
    String action() default "";
    boolean recordResult() default true;
}
