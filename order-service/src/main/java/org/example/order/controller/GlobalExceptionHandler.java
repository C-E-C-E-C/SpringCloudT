package org.example.order.controller;

import cn.dev33.satoken.exception.NotLoginException;
import org.example.common.pojo.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotLoginException.class)
    public Result<Void> handleNotLogin(NotLoginException e) {
        return Result.fail(e.getMessage() == null ? "请先登录" : e.getMessage());
    }

    /**
     * 兜底处理未捕获异常。
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception exception) {
        return Result.fail(exception.getMessage() == null ? "系统异常" : exception.getMessage());
    }
}