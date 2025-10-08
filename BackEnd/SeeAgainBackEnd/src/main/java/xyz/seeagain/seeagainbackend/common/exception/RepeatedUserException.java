package xyz.seeagain.seeagainbackend.common.exception;

/**
 * 账号重复异常
 */
public class RepeatedUserException extends BaseException {
    public RepeatedUserException() {}
    public RepeatedUserException(String message) {
        super(message);
    }
}
