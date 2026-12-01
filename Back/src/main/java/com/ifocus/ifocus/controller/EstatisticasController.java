package com.ifocus.ifocus.controller;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.service.AuthenticatedUserService;
import com.ifocus.ifocus.service.EstatisticasService;

@RestController
@RequestMapping("/api/estatisticas")
public class EstatisticasController {

    private final EstatisticasService estatisticasService;
    private final AuthenticatedUserService authenticatedUserService;

    public EstatisticasController(
            EstatisticasService estatisticasService,
            AuthenticatedUserService authenticatedUserService) {
        this.estatisticasService = estatisticasService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public Map<String, Object> buscar(
            @RequestParam(defaultValue = "1s") String periodo,
            Authentication authentication) {
        User usuario = authenticatedUserService.requireUser(authentication);
        return estatisticasService.buscar(usuario, periodo);
    }
}
