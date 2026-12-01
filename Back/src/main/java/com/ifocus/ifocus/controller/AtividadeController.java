package com.ifocus.ifocus.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import com.ifocus.ifocus.DTO.AtividadeDTO;
import com.ifocus.ifocus.DTO.AtividadeResumoDTO;
import com.ifocus.ifocus.models.Atividade_Status;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.service.AuthenticatedUserService;
import com.ifocus.ifocus.service.AtividadeService;

@RestController
@RequestMapping({"/atividade", "/api/atividade"})

public class AtividadeController {
    @Autowired

    private AtividadeService atividadeService;
    @Autowired
    private AuthenticatedUserService authenticatedUserService;

    @GetMapping("/listar") 
    public List<AtividadeDTO>Listar(Authentication authentication){
        return atividadeService.listar(authenticatedUserService.requireUser(authentication))
                .stream().map(AtividadeDTO::new).toList();
  }
    // criar/cadastrar atividade
    @PostMapping ("/cadastrar")
    public AtividadeDTO insert (@RequestBody AtividadeDTO dto, Authentication authentication){
        return atividadeService.insert(dto, authenticatedUserService.requireUser(authentication));
    }

    @GetMapping("/resumo")
    public ResponseEntity<AtividadeResumoDTO> obterResumo(Authentication authentication) {
        return ResponseEntity.ok(atividadeService.obterResumoAtividades(
                authenticatedUserService.requireUser(authentication)));
    }

    // Mover de fase no Kanban / Alterar Status 
    @PatchMapping("/{id}/status")
    public ResponseEntity<AtividadeDTO> atualizarStatus(
            @PathVariable Long id, 
            @RequestParam Atividade_Status novoStatus,
            Authentication authentication) {
        User usuario = authenticatedUserService.requireUser(authentication);
        return ResponseEntity.ok(new AtividadeDTO(atividadeService.atualizarStatus(id, novoStatus, usuario)));
    }

    // Excluir atividade (RF007)[cite: 1]
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id, Authentication authentication) {
        atividadeService.deletar(id, authenticatedUserService.requireUser(authentication));
        return ResponseEntity.noContent().build();
    }

}