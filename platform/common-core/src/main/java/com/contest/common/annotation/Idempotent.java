package com.contest.common.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {
    String key() default "";
    TimeUnit unit() default TimeUnit.SECONDS;
    long expire() default 300;
}
