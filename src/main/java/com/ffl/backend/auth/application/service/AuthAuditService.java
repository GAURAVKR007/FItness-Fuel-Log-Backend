package com.ffl.backend.auth.application.service;

import com.ffl.backend.auth.domain.entity.AuthAuditLog;
import com.ffl.backend.auth.domain.enums.AuthAuditEventType;
import com.ffl.backend.auth.domain.repository.AuthAuditLogRepository;
import com.ffl.backend.users.domain.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthAuditService {

    private final AuthAuditLogRepository
            authAuditLogRepository;

    public void log(
            AuthAuditEventType eventType,
            User user,
            String ipAddress
    ) {

        AuthAuditLog auditLog =
                AuthAuditLog.builder()
                        .eventType(eventType)
                        .user(user)
                        .ipAddress(ipAddress)
                        .build();

        authAuditLogRepository.save(auditLog);
    }
}