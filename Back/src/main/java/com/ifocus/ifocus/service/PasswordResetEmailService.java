package com.ifocus.ifocus.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "ifocus.email.enabled", havingValue = "true")
public class PasswordResetEmailService {

    private final JavaMailSender mailSender;
    private final String senderAddress;

    public PasswordResetEmailService(
            JavaMailSender mailSender,
            @Value("${IFOCUS_MAIL_FROM:}") String senderAddress) {
        this.mailSender = mailSender;
        this.senderAddress = senderAddress;
    }

    public void sendRecoveryCode(String email, String token) {
        if (senderAddress.isBlank()) {
            throw new IllegalStateException("Configure IFOCUS_MAIL_FROM before enabling password recovery.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(email);
        message.setSubject("Código para redefinir sua senha do iFocus");
        message.setText("Use este código no aplicativo para redefinir sua senha: " + token
                + "\n\nO código expira em 15 minutos. Se você não solicitou a recuperação, ignore esta mensagem.");
        mailSender.send(message);
    }
}
