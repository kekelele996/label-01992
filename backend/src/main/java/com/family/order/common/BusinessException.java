package com.family.order.common;

import lombok.Getter;

/**
 * 业务异常，用于在 Service 层抛出可控的错误信息
 */
@Getter
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = -1;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
