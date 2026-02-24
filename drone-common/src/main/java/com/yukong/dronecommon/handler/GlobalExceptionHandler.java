package com.yukong.dronecommon.handler;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronecommon.exception.BusinessException;
import com.yukong.dronecommon.exception.InventoryException;
import com.yukong.dronecommon.exception.OrderException;
import com.yukong.dronecommon.exception.SentinelBlockedException;
import com.yukong.dronecommon.exception.UserException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理系统中抛出的异常
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理业务异常
     *
     * @param request 当前请求
     * @param e       业务异常
     * @return 统一响应格式
     */
    @ExceptionHandler(value = BusinessException.class)
    public ApiResponse<String> handleBusinessException(HttpServletRequest request, BusinessException e) {
        logger.error("业务异常, 请求地址: {}, 异常信息: {}", request.getRequestURL(), e.getMessage(), e);
        return ApiResponse.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理用户相关异常
     *
     * @param request 当前请求
     * @param e       用户异常
     * @return 统一响应格式
     */
    @ExceptionHandler(value = UserException.class)
    public ApiResponse<String> handleUserException(HttpServletRequest request, UserException e) {
        logger.error("用户异常, 请求地址: {}, 异常信息: {}", request.getRequestURL(), e.getMessage(), e);
        return ApiResponse.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理订单相关异常
     *
     * @param request 当前请求
     * @param e       订单异常
     * @return 统一响应格式
     */
    @ExceptionHandler(value = OrderException.class)
    public ApiResponse<String> handleOrderException(HttpServletRequest request, OrderException e) {
        logger.error("订单异常, 请求地址: {}, 异常信息: {}", request.getRequestURL(), e.getMessage(), e);
        return ApiResponse.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理库存相关异常
     *
     * @param request 当前请求
     * @param e       库存异常
     * @return 统一响应格式
     */
    @ExceptionHandler(value = InventoryException.class)
    public ApiResponse<String> handleInventoryException(HttpServletRequest request, InventoryException e) {
        logger.error("库存异常, 请求地址: {}, 异常信息: {}", request.getRequestURL(), e.getMessage(), e);
        return ApiResponse.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理Sentinel限流/熔断异常
     *
     * @param request 当前请求
     * @param e       Sentinel异常
     * @return 统一响应格式
     */
    @ExceptionHandler(value = SentinelBlockedException.class)
    public ApiResponse<String> handleSentinelBlockedException(HttpServletRequest request, SentinelBlockedException e) {
        logger.warn("Sentinel限流/熔断, 请求地址: {}, 异常信息: {}", request.getRequestURL(), e.getMessage());
        return ApiResponse.error(429, "系统繁忙，请稍后再试");
    }

    /**
     * 处理参数验证异常
     *
     * @param request 当前请求
     * @param e       参数验证异常
     * @return 统一响应格式
     */
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ApiResponse<String> handleMethodArgumentNotValidException(HttpServletRequest request, MethodArgumentNotValidException e) {
        logger.warn("参数验证异常, 请求地址: {}, 异常信息: {}", request.getRequestURL(), e.getMessage());
        String errorMessage = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ApiResponse.error(BusinessException.VALIDATION_ERROR, errorMessage);
    }

    /**
     * 处理404异常
     *
     * @param request 当前请求
     * @param e       404异常
     * @return 统一响应格式
     */
    @ExceptionHandler(value = NoHandlerFoundException.class)
    public ApiResponse<String> handleNoHandlerFoundException(HttpServletRequest request, NoHandlerFoundException e) {
        logger.warn("404异常, 请求地址: {}, 异常信息: {}", request.getRequestURL(), e.getMessage());
        return ApiResponse.error(BusinessException.NOT_FOUND, "请求的资源不存在");
    }

    /**
     * 处理系统异常
     *
     * @param request 当前请求
     * @param e       系统异常
     * @return 统一响应格式
     */
    @ExceptionHandler(value = Exception.class)
    public ApiResponse<String> handleException(HttpServletRequest request, Exception e) {
        logger.error("系统异常, 请求地址: {}, 异常信息: {}", request.getRequestURL(), e.getMessage(), e);
        // 避免敏感信息泄露，返回通用错误信息
        return ApiResponse.error("系统内部错误，请联系管理员");
    }
}