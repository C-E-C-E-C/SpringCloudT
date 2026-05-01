package org.example.cart.controller;

import cn.dev33.satoken.exception.NotLoginException;
import org.example.common.pojo.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotLoginException.class)
    public Result<Void> handleNotLogin(NotLoginException e) {
        return Result.fail(e.getMessage() == null ? "请先登录" : e.getMessage());
    }

    @ExceptionHandler({RedisConnectionFailureException.class, RedisSystemException.class})
    public Result<Void> handleRedisException(Exception exception) {
        Throwable root = getRootCause(exception);
        log.error("Redis 调用失败，异常类型: {}, 根因: {}", exception.getClass().getName(), root.getMessage(), exception);
        return Result.fail("Redis连接失败: " + (root.getMessage() == null ? "未知原因" : root.getMessage()));
    }

    /**
     * 兜底处理未捕获异常。
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception exception) {
        Throwable root = getRootCause(exception);
        log.error("系统异常，异常类型: {}, 根因: {}", exception.getClass().getName(), root.getMessage(), exception);
        return Result.fail(exception.getMessage() == null ? "系统异常" : exception.getMessage());
    }

    private Throwable getRootCause(Throwable throwable) {
        Throwable root = throwable;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        return root;
    }
}
