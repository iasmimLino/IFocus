package com.ifocus.ifocus.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import com.ifocus.ifocus.DTO.MateriaDTO;
import com.ifocus.ifocus.DTO.MateriaRequestDTO;
import com.ifocus.ifocus.service.AuthenticatedUserService;
import com.ifocus.ifocus.service.MateriaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/materias")
public class MateriaController {

    private final MateriaService materiaService;
    private final AuthenticatedUserService authenticatedUserService;

    public MateriaController(MateriaService materiaService, AuthenticatedUserService authenticatedUserService) {
        this.materiaService = materiaService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public List<MateriaDTO> listar(Authentication authentication) {
        return materiaService.listar(authenticatedUserService.requireUser(authentication));
    }

    @PostMapping
    public ResponseEntity<MateriaDTO> criar(
            @Valid @RequestBody MateriaRequestDTO request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                materiaService.criar(request, authenticatedUserService.requireUser(authentication)));
    }
}
