package com.yukong.dronecommon.config;

import com.yukong.dronecommon.handler.GlobalExceptionHandler;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Component;

/**
 * 公共异常处理配置类
 * 导入全局异常处理器，确保在所有业务服务中生效
 */
@Component
@Import(GlobalExceptionHandler.class)
public class GlobalExceptionHandlerConfig {
}