package com.example.malldemo.common;

import com.example.malldemo.dto.ProductVO;
import com.example.malldemo.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;


import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

// 处理页面 Controller 的异常，返回可跳转的地址而不是 JSON。
@ControllerAdvice
@Order(2)
@Slf4j
public class PageExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("页面业务异常：{}", e.getMessage());
        String msg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        String back = request.getRequestURI().startsWith("/orders") ? "/orders" : "/products";
        return "redirect:" + back + "?err=" + msg;
    }

}
