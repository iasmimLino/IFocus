package com.ifocus.ifocus.service;

import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.util.EnumSet;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.models.UserAdmin;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class AdminTokenService {

    private static final Logger logger = LoggerFactory.getLogger(AdminTokenService.class);
    private static final Duration TOKEN_LIFETIME = Duration.ofHours(8);

    private final SecretKey signingKey;

    public AdminTokenService(@Value("${IFOCUS_JWT_SECRET:}") String configuredSecret) {
        if (configuredSecret == null || configuredSecret.isBlank()) {
            signingKey = Keys.hmacShaKeyFor(loadOrCreateLocalSecret());
            logger.warn("IFOCUS_JWT_SECRET is unset; using the persistent local signing key in data/ifocus-jwt.key.");
        } else {
            byte[] secretBytes = configuredSecret.getBytes(StandardCharsets.UTF_8);
            if (secretBytes.length < 32) {
                throw new IllegalArgumentException("IFOCUS_JWT_SECRET must contain at least 32 bytes.");
            }
            signingKey = Keys.hmacShaKeyFor(secretBytes);
        }
    }

    public String issue(UserAdmin admin) {
        Instant issuedAt = Instant.now();
        return Jwts.builder()
                .setSubject(Long.toString(admin.getId_disciplina()))
                .setId(UUID.randomUUID().toString())
                .claim("login", admin.getLogin())
                .claim("role", "ADMIN")
                .setIssuedAt(Date.from(issuedAt))
                .setExpiration(Date.from(issuedAt.plus(TOKEN_LIFETIME)))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public String issueStudent(User user) {
        Instant issuedAt = Instant.now();
        return Jwts.builder()
                .setSubject(Long.toString(user.getId_user()))
                .setId(UUID.randomUUID().toString())
                .claim("email", user.getEmail())
                .claim("role", "STUDENT")
                .setIssuedAt(Date.from(issuedAt))
                .setExpiration(Date.from(issuedAt.plus(TOKEN_LIFETIME)))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private byte[] loadOrCreateLocalSecret() {
        Path secretPath = Path.of("data", "ifocus-jwt.key");
        try {
            Files.createDirectories(secretPath.getParent());
            try {
                byte[] secret = new byte[32];
                new SecureRandom().nextBytes(secret);
                try {
                    Files.createFile(secretPath, PosixFilePermissions.asFileAttribute(
                            EnumSet.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE)));
                } catch (UnsupportedOperationException exception) {
                    Files.createFile(secretPath);
                }
                Files.write(secretPath, secret, StandardOpenOption.WRITE);
                return secret;
            } catch (FileAlreadyExistsException exception) {
                byte[] secret = Files.readAllBytes(secretPath);
                if (secret.length < 32) {
                    throw new IllegalStateException("The local JWT signing key is invalid.");
                }
                return secret;
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Set IFOCUS_JWT_SECRET or allow the backend to create data/ifocus-jwt.key.",
                    exception);
        }
    }
}
