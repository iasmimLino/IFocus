package com.ifocus.ifocus.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ifocus.ifocus.DTO.UserProfileDTO;
import com.ifocus.ifocus.DTO.UserProfileUpdateDTO;
import com.ifocus.ifocus.service.AuthenticatedUserService;
import com.ifocus.ifocus.service.UserProfileService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios/me")
public class UserProfileController {

    private final UserProfileService profileService;
    private final AuthenticatedUserService authenticatedUserService;

    public UserProfileController(
            UserProfileService profileService,
            AuthenticatedUserService authenticatedUserService) {
        this.profileService = profileService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public UserProfileDTO buscar(Authentication authentication) {
        return profileService.buscar(authenticatedUserService.requireUser(authentication));
    }

    @PutMapping
    public UserProfileDTO atualizar(
            @Valid @RequestBody UserProfileUpdateDTO request,
            Authentication authentication) {
        return profileService.atualizar(authenticatedUserService.requireUser(authentication), request);
    }
}
