package com.xiay.blog.common.exception;

import lombok.Getter;
import lombok.Setter;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/8/13 上午2:09
 * @Description
 */
@Getter
@Setter
public class BizException extends RuntimeException {
    // 异常码
    private String errorCode;
    // 错误信息
    private String errorMessage;

    public BizException(BaseExceptionInterface baseExceptionInterface) {
        this.errorCode = baseExceptionInterface.getErrorCode();
        this.errorMessage = baseExceptionInterface.getErrorMessage();
    }
}