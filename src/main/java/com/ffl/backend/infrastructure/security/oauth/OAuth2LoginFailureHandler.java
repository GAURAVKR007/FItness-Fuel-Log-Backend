package com.ffl.backend.infrastructure.security.oauth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class OAuth2LoginFailureHandler
        extends SimpleUrlAuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException {

        String ipAddress =
                request.getRemoteAddr();

        if ("0:0:0:0:0:0:0:1".equals(ipAddress)) {

            ipAddress = "127.0.0.1";
        }

        log.warn(
                """

                [GOOGLE_LOGIN_FAILED]
                ip={}
                reason={}
                """,
                ipAddress,
                exception.getMessage()
        );

        response.sendRedirect(
                "http://localhost:3000/oauth-error"
        );
    }
}