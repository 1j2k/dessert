package com.hsxy.dessert.controller;

import com.hsxy.dessert.Util.Result;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AccessDeniedException.class)
    public Result handleAccessDenied() {

        return Result.error("权限不足").code(403);
    }

    @ExceptionHandler(AuthenticationException.class)
    public Result handleAuthError() {

        return Result.error("未登录").code(401);
    }
}