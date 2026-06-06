package com.xiay.blog.jwt.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/8/18 03:22
 * @Description
 */
public class UsernameOrPasswordNullException extends AuthenticationException {
    public UsernameOrPasswordNullException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public UsernameOrPasswordNullException(String msg) {
        super(msg);
    }
}