package com.ygm.order.controller.advice;

import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.R;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 订单模块控制器层异常统一转为 {@link R}，避免裸异常泄漏到客户端。
 */
@Slf4j
@Order(1)
@RestControllerAdvice(basePackages = "com.ygm.order.controller")
public class GlobalExceptionHandler {

    /**
     * 参数类非法参数：记 warn 并返回失败消息。
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public R<Void> handleIllegalArgument(IllegalArgumentException e) {
        log.warn("{}", e.getMessage());
        return R.fail(e.getMessage());
    }
}
