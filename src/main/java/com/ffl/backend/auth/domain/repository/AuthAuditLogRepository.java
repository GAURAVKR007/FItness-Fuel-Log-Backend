package com.ffl.backend.auth.domain.repository;

import com.ffl.backend.auth.domain.entity.AuthAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuthAuditLogRepository
        extends JpaRepository<AuthAuditLog, UUID> {
}