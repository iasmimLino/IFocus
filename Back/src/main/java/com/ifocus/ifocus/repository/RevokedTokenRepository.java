package com.ifocus.ifocus.repository;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ifocus.ifocus.models.RevokedToken;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, String> {
    void deleteByExpiresAtBefore(Instant instant);
}
