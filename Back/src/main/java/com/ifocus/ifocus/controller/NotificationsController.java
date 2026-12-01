package com.ifocus.ifocus.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ifocus.ifocus.DTO.NotificationPreferencesDTO;
import com.ifocus.ifocus.DTO.NotificationPreferencesUpdateDTO;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.service.AuthenticatedUserService;
import com.ifocus.ifocus.service.NotificationPreferencesService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/notificacoes")
public class NotificationsController {

    private final AuthenticatedUserService authenticatedUserService;
    private final NotificationPreferencesService preferencesService;

    public NotificationsController(
            AuthenticatedUserService authenticatedUserService,
            NotificationPreferencesService preferencesService) {
        this.authenticatedUserService = authenticatedUserService;
        this.preferencesService = preferencesService;
    }

    @GetMapping
    public List<Map<String, Object>> listarNotificacoes(Authentication authentication) {
        authenticatedUserService.requireUser(authentication);
        return List.of();
    }

    @GetMapping("/config")
    public NotificationPreferencesDTO buscarPreferencias(Authentication authentication) {
        User user = authenticatedUserService.requireUser(authentication);
        return preferencesService.buscar(user);
    }

    @PutMapping("/config")
    public NotificationPreferencesDTO atualizarPreferencias(
            @Valid @RequestBody NotificationPreferencesUpdateDTO request,
            Authentication authentication) {
        User user = authenticatedUserService.requireUser(authentication);
        return preferencesService.atualizar(user, request);
    }
}
