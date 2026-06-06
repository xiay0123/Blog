package com.xiay.blog.common.aspect;

import java.lang.annotation.*;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/8/13 上午1:03
 * @Description
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
@Documented
public @interface ApiOperationLog {
    /**
     * API 功能描述
     *
     * @return
     */
    String description() default "";
}
