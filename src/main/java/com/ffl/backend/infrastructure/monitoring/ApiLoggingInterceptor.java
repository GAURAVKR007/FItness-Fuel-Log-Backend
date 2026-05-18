package com.ffl.backend.infrastructure.monitoring;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class ApiLoggingInterceptor
        implements HandlerInterceptor {

    private static final String
            START_TIME_ATTRIBUTE =
            "requestStartTime";

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {

        request.setAttribute(
                START_TIME_ATTRIBUTE,
                System.currentTimeMillis()
        );

        return true;
    }

    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            Exception ex
    ) {

        Long startTime =
                (Long) request.getAttribute(
                        START_TIME_ATTRIBUTE
                );

        long duration =
                System.currentTimeMillis()
                        - startTime;

        String ipAddress =
                request.getRemoteAddr();

        if ("0:0:0:0:0:0:0:1".equals(ipAddress)) {
            ipAddress = "127.0.0.1";
        }

        log.info(
                """
                        
                        [REQUEST]
                        method={}
                        path={}
                        status={}
                        duration={}ms
                        ip={}
                        """,
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                duration,
                ipAddress
        );
    }
}