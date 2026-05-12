package com.ffl.backend.infrastructure.mail;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendPasswordResetOtp(
            String toEmail,
            String otp
    ) {

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setTo(toEmail);

        message.setSubject(
                "FFL Password Reset OTP"
        );

        message.setText(
                """
                Your FFL password reset OTP is:
                                
                %s
                                
                This OTP will expire in 10 minutes.
                                
                If you did not request this,
                please ignore this email.
                """.formatted(otp)
        );

        mailSender.send(message);
    }
}