package com.ifocus.ifocus.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import com.ifocus.ifocus.DTO.CronogramaDTO;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.service.AuthenticatedUserService;
import com.ifocus.ifocus.service.CronogramaService;

@RestController
@RequestMapping("/cronogramas") 
public class CronogramaController {

    private final CronogramaService cronogramaService;
    private final AuthenticatedUserService authenticatedUserService;

    public CronogramaController(
            CronogramaService cronogramaService,
            AuthenticatedUserService authenticatedUserService) {
        this.cronogramaService = cronogramaService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public ResponseEntity<List<CronogramaDTO>> listar(Authentication authentication) {
        List<CronogramaDTO> cronogramas = cronogramaService.listar(usuario(authentication));
        return ResponseEntity.ok(cronogramas);
    }

    @PostMapping
    public ResponseEntity<CronogramaDTO> insert(
            @Validated @RequestBody CronogramaDTO dto,
            Authentication authentication) {
        CronogramaDTO novoCronograma = cronogramaService.insert(dto, usuario(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(novoCronograma);
    }

    // Essencial para o RF008 (Ajustar horários/tarefas)
    @PutMapping("/{id}")
    public ResponseEntity<CronogramaDTO> atualizar(
            @PathVariable Long id,
            @Validated @RequestBody CronogramaDTO dto,
            Authentication authentication) {
        CronogramaDTO atualizado = cronogramaService.atualizar(id, dto, usuario(authentication));
        return ResponseEntity.ok(atualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id, Authentication authentication) {
        cronogramaService.deletar(id, usuario(authentication));
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/turma/{idTurma}")
    public ResponseEntity<List<CronogramaDTO>> listarPorTurma(
            @PathVariable Long idTurma,
            Authentication authentication) {
        return ResponseEntity.ok(cronogramaService.listarPorTurma(idTurma, usuario(authentication)));
    }

    private User usuario(Authentication authentication) {
        return authenticatedUserService.requireUser(authentication);
    }
}