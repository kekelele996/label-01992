package com.family.order.common;

/**
 * 权限不足异常，用于非主人执行主人专属操作时抛出
 */
public class ForbiddenException extends BusinessException {
    public ForbiddenException(String message) {
        super(403, message);
    }

    public ForbiddenException() {
        super(403, "权限不足，仅主人可执行此操作");
    }
}
