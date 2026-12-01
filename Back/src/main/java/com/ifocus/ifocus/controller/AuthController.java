package com.ifocus.ifocus.controller;

import com.ifocus.ifocus.DTO.LoginDTO;
import com.ifocus.ifocus.DTO.UserAuthResponseDTO;
import com.ifocus.ifocus.DTO.UserRegistrationRequestDTO;
import com.ifocus.ifocus.service.UserService;
import com.ifocus.ifocus.service.PasswordResetService;
import com.ifocus.ifocus.DTO.PasswordResetRequestDTO;
import com.ifocus.ifocus.DTO.PasswordResetConfirmDTO;
import com.ifocus.ifocus.DTO.PasswordChangeRequestDTO;
import com.ifocus.ifocus.service.AuthenticatedUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final PasswordResetService passwordResetService;
    private final AuthenticatedUserService authenticatedUserService;

    public AuthController(
            UserService userService,
            PasswordResetService passwordResetService,
            AuthenticatedUserService authenticatedUserService) {
        this.userService = userService;
        this.passwordResetService = passwordResetService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserAuthResponseDTO> register(@Valid @RequestBody UserRegistrationRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @PostMapping("/login")
    public UserAuthResponseDTO login(@Valid @RequestBody LoginDTO request) {
        return userService.login(request.getEmailOuCpf(), request.getSenha());
    }

    @GetMapping("/me")
    public ResponseEntity<Void> me(Authentication authentication) {
        return authentication == null
                ? ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
                : ResponseEntity.noContent().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        userService.revokeToken(authorization.substring("Bearer ".length()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password-reset/request")
    public ResponseEntity<Void> requestPasswordReset(@Valid @RequestBody PasswordResetRequestDTO request) {
        passwordResetService.requestReset(request.getEmail());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/password-reset/confirm")
    public ResponseEntity<Void> confirmPasswordReset(@Valid @RequestBody PasswordResetConfirmDTO request) {
        passwordResetService.confirmReset(request.getToken(), request.getSenha());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password/change")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody PasswordChangeRequestDTO request,
            Authentication authentication) {
        userService.alterarSenha(
                authenticatedUserService.requireUser(authentication),
                request.getSenhaAtual(),
                request.getNovaSenha());
        return ResponseEntity.noContent().build();
    }
}
