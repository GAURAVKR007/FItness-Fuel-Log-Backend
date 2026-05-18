package com.ffl.backend.infrastructure.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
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
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("FFL Password Reset OTP");
            helper.setText(buildPasswordResetTemplate(otp), true);

            mailSender.send(message);

        } catch (MessagingException ex) {
            throw new RuntimeException("Failed to send password reset email");
        }
    }

    @Async
    public void sendEmailVerificationOtp(
            String toEmail,
            String otp
    ) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Verify Your FFL Account");
            helper.setText(buildVerificationTemplate(otp), true);

            mailSender.send(message);

        } catch (MessagingException ex) {
            throw new RuntimeException("Failed to send verification email");
        }
    }

    private String buildVerificationTemplate(String otp) {
        return """
                <div style="
                    margin:0;
                    padding:32px 16px;
                    background:#111218;
                    font-family:Arial,sans-serif;
                ">
                    <div style="
                        max-width:460px;
                        margin:auto;
                        background:#171821;
                        border:1px solid #262836;
                        border-radius:20px;
                        overflow:hidden;
                    ">

                        <!-- Header -->
                        <div style="padding:28px 32px 16px 32px; text-align:center;">

                            <div style="
                                width:52px;
                                height:52px;
                                margin:auto;
                                border-radius:14px;
                                background:linear-gradient(135deg,#9B6DFF,#5DADE2);
                                line-height:52px;
                                color:#FFFFFF;
                                font-size:16px;
                                font-weight:800;
                                letter-spacing:1px;
                            ">FFL</div>

                            <h1 style="
                                color:#F5F5F5;
                                font-size:22px;
                                margin:16px 0 8px;
                                font-weight:700;
                            ">Verify your email</h1>

                            <p style="
                                color:#8A8FA3;
                                font-size:14px;
                                line-height:1.6;
                                margin:0;
                            ">Use the OTP below to verify your FFL account.</p>

                        </div>

                        <!-- OTP -->
                        <div style="padding:0 32px 28px 32px; text-align:center;">

                            <div style="
                                display:inline-block;
                                background:#111218;
                                border:1px solid #2A2D3A;
                                border-radius:14px;
                                padding:14px 28px;
                                margin-bottom:14px;
                            ">
                                <span style="
                                    color:#72F4B4;
                                    font-size:30px;
                                    font-weight:800;
                                    letter-spacing:8px;
                                    white-space:nowrap;
                                ">%s</span>
                            </div>

                            <p style="
                                margin:0;
                                color:#8A8FA3;
                                font-size:12px;
                                line-height:1.6;
                            ">Expires in 10 minutes</p>

                        </div>

                        <!-- Footer -->
                        <div style="
                            border-top:1px solid #262836;
                            padding:12px;
                            text-align:center;
                        ">
                            <p style="color:#6B7280; font-size:11px; margin:0;">
                                © 2026 FFL · Push Beyond Limits
                            </p>
                        </div>

                    </div>
                </div>
                """.formatted(otp);
    }

    private String buildPasswordResetTemplate(String otp) {
        return """
                <div style="
                    margin:0;
                    padding:32px 16px;
                    background:#111218;
                    font-family:Arial,sans-serif;
                ">
                    <div style="
                        max-width:460px;
                        margin:auto;
                        background:#171821;
                        border:1px solid #262836;
                        border-radius:20px;
                        overflow:hidden;
                    ">

                        <!-- Header -->
                        <div style="padding:28px 32px 16px 32px; text-align:center;">

                            <div style="
                                width:52px;
                                height:52px;
                                margin:auto;
                                border-radius:14px;
                                background:linear-gradient(135deg,#FF9B6A,#9B6DFF);
                                line-height:52px;
                                color:#FFFFFF;
                                font-size:16px;
                                font-weight:800;
                                letter-spacing:1px;
                            ">FFL</div>

                            <h1 style="
                                color:#F5F5F5;
                                font-size:22px;
                                margin:16px 0 8px;
                                font-weight:700;
                            ">Reset password</h1>

                            <p style="
                                color:#8A8FA3;
                                font-size:14px;
                                line-height:1.6;
                                margin:0;
                            ">Use the OTP below to reset your FFL password securely.</p>

                        </div>

                        <!-- OTP -->
                        <div style="padding:0 32px 28px 32px; text-align:center;">

                            <div style="
                                display:inline-block;
                                background:#111218;
                                border:1px solid #2A2D3A;
                                border-radius:14px;
                                padding:14px 28px;
                                margin-bottom:14px;
                            ">
                                <span style="
                                    color:#FF9B6A;
                                    font-size:30px;
                                    font-weight:800;
                                    letter-spacing:8px;
                                    white-space:nowrap;
                                ">%s</span>
                            </div>

                            <p style="
                                margin:0 0 6px;
                                color:#8A8FA3;
                                font-size:12px;
                                line-height:1.6;
                            ">Expires in 10 minutes</p>

                            <p style="
                                margin:0;
                                color:#6B7280;
                                font-size:11px;
                                line-height:1.6;
                            ">If you didn't request this, please ignore this email.</p>

                        </div>

                        <!-- Footer -->
                        <div style="
                            border-top:1px solid #262836;
                            padding:12px;
                            text-align:center;
                        ">
                            <p style="color:#6B7280; font-size:11px; margin:0;">
                                © 2026 FFL · Push Beyond Limits
                            </p>
                        </div>

                    </div>
                </div>
                """.formatted(otp);
    }
}
