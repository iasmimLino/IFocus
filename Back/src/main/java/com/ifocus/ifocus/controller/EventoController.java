package com.ifocus.ifocus.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import com.ifocus.ifocus.DTO.EventoDTO;
import com.ifocus.ifocus.models.Atividade_Status;
import com.ifocus.ifocus.models.Evento;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.service.AuthenticatedUserService;
import com.ifocus.ifocus.service.EventoService;

@RestController
@RequestMapping({"/evento", "/eventos", "/api/eventos"})

public class EventoController {
    @Autowired

    EventoService eventoService;
    @Autowired
    AuthenticatedUserService authenticatedUserService;

    @GetMapping("/listar") 
  public List<Evento>Listar(Authentication authentication){
      return eventoService.Listar(authenticatedUserService.requireUser(authentication));
  }

     @PostMapping ("/cadastrar")
    public EventoDTO insert (@RequestBody EventoDTO dto, Authentication authentication){
        return eventoService.insert(dto, authenticatedUserService.requireUser(authentication));
    }
    @GetMapping("/calendario/{idUser}")
    public List<Evento> obterCalendarioSincronizado(@PathVariable Long idUser, Authentication authentication) {
        User usuario = authenticatedUserService.requireUser(authentication);
        if (!Long.valueOf(usuario.getId_user()).equals(idUser)) {
          throw new org.springframework.web.server.ResponseStatusException(
              org.springframework.http.HttpStatus.FORBIDDEN, "Não é permitido acessar os eventos de outra conta.");
        }
        return eventoService.listarCalendarioSincronizado(idUser);
    }

    @GetMapping({"", "/"})
    public List<EventoDTO> listarEventos(Authentication authentication) {
      return eventoService.Listar(authenticatedUserService.requireUser(authentication))
          .stream().map(EventoDTO::new).toList();
    }

    @PostMapping({"", "/"})
    public EventoDTO criarEvento(@RequestBody EventoDTO dto, Authentication authentication) {
      return eventoService.insert(dto, authenticatedUserService.requireUser(authentication));
    }

    @PutMapping("/{id}")
    public EventoDTO atualizarEvento(@PathVariable Long id, @RequestBody EventoDTO dto, Authentication authentication) {
      return eventoService.atualizar(id, dto, authenticatedUserService.requireUser(authentication));
    }

    @PatchMapping("/{id}/status")
    public EventoDTO atualizarStatusKanban(
        @PathVariable Long id,
        @RequestParam Atividade_Status novoStatus,
        Authentication authentication) {
      return eventoService.atualizarStatusKanban(
          id, novoStatus, authenticatedUserService.requireUser(authentication));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarEvento(@PathVariable Long id, Authentication authentication) {
      eventoService.deletar(id, authenticatedUserService.requireUser(authentication));
      return ResponseEntity.noContent().build();
    }
}    