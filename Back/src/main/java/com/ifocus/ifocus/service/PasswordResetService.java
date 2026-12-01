package com.ifocus.ifocus.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ifocus.ifocus.models.PasswordResetToken;
import com.ifocus.ifocus.repository.PasswordResetTokenRepository;
import com.ifocus.ifocus.repository.UserRepository;

@Service
public class PasswordResetService {

    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(15);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectProvider<PasswordResetEmailService> emailService;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            ObjectProvider<PasswordResetEmailService> emailService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public void requestReset(String email) {
        PasswordResetEmailService sender = emailService.getIfAvailable();
        if (sender == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Recuperação indisponível: configure o envio de e-mail do backend.");
        }

        String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
        var user = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (user.isEmpty()) {
            return;
        }

        Instant now = Instant.now();
        tokenRepository.deleteByExpiresAtBefore(now);
        tokenRepository.deleteByUser(user.get());

        byte[] randomToken = new byte[32];
        SECURE_RANDOM.nextBytes(randomToken);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomToken);
        PasswordResetToken resetToken = tokenRepository.saveAndFlush(
                new PasswordResetToken(hash(token), user.get(), now.plus(TOKEN_LIFETIME)));

        try {
            sender.sendRecoveryCode(normalizedEmail, token);
        } catch (org.springframework.mail.MailException | IllegalStateException exception) {
            tokenRepository.delete(resetToken);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Não foi possível enviar o e-mail de recuperação. Tente novamente mais tarde.",
                    exception);
        }
    }

    @Transactional
    public void confirmReset(String token, String newPassword) {
        if (newPassword == null || newPassword.length() < 8 || newPassword.length() > 72
                || !newPassword.matches("(?s).*\\d.*")
                || newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A senha deve ter pelo menos 8 caracteres, 1 número e no máximo 72 bytes.");
        }

        Instant now = Instant.now();
        PasswordResetToken resetToken = tokenRepository.findByTokenHashAndExpiresAtAfter(hash(token), now)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Código inválido ou expirado."));

        var user = resetToken.getUser();
        user.setSenha(passwordEncoder.encode(newPassword));
        userRepository.saveAndFlush(user);
        tokenRepository.deleteByUser(user);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }
}
