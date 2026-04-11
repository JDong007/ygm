package com.ygm.social.controller.advice;

import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.R;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 喵友圈模块控制器异常统一处理。
 */
@Slf4j
@Order(1)
@RestControllerAdvice(basePackages = "com.ygm.social.controller")
public class GlobalExceptionHandler {

    /**
     * 非法参数异常转统一响应。
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public R<Void> handleIllegalArgument(IllegalArgumentException e) {
        log.warn("{}", e.getMessage());
        return R.fail(e.getMessage());
    }
}
