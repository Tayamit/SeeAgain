package xyz.seeagain.seeagainbackend.common.exception;

/**
 * 权限不足异常
 */
public class InsufficientPermissionException extends BaseException {
    public InsufficientPermissionException() {}
    public InsufficientPermissionException(String message) {
        super(message);
    }
}
