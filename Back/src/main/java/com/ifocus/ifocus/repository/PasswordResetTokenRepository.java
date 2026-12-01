package com.ifocus.ifocus.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ifocus.ifocus.models.PasswordResetToken;
import com.ifocus.ifocus.models.User;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByTokenHashAndExpiresAtAfter(String tokenHash, Instant instant);
    void deleteByUser(User user);
    void deleteByExpiresAtBefore(Instant instant);
}
