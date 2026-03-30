package xyz.seeagain.seeagainbackend.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import xyz.seeagain.seeagainbackend.common.constant.MessageConstant;
import xyz.seeagain.seeagainbackend.common.exception.BaseException;
import xyz.seeagain.seeagainbackend.common.result.Result;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(BaseException ex) {
        log.error("异常信息:{}",ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 处理数据库记录重复异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(SQLIntegrityConstraintViolationException ex) {
        String message = ex.getMessage();
        if (message.contains("Duplicate entry")) {
            String[]split =message.split(" ");
            String username = split[2];
            String msg = username + MessageConstant.ALREADY_EXISTS;
            return Result.error(msg);
        } else {
            return Result.error(MessageConstant.UNKNOWN_ERROR);
        }
    }

    /**
     * 处理通用运行时异常
     * @param ex
     * @return
     */
    @ExceptionHandler(RuntimeException.class)
    public Result exceptionHandler(RuntimeException ex) {
        log.error("运行时异常: {}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 处理所有未捕获的异常
     * @param ex
     * @return
     */
    @ExceptionHandler(Exception.class)
    public Result exceptionHandler(Exception ex) {
        log.error("系统异常: {}", ex.getMessage(), ex);
        return Result.error(MessageConstant.UNKNOWN_ERROR);
    }
}
