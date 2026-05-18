package com.ffl.backend.auth.domain.entity;

import org.hibernate.annotations.DynamicUpdate;
import com.ffl.backend.shared.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_verification_tokens")
@DynamicUpdate
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationToken
        extends AuditableEntity {

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private boolean used;

    @Column(nullable = false)
    private boolean verified;

    @Column
    private String verifiedSignupToken;

    @Column(nullable = false)
    private LocalDateTime expiryDate;
}