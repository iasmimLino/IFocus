package com.ifocus.ifocus.controller;

import java.util.List;
import java.util.Map;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ifocus.ifocus.DTO.TurmaDTO;
import com.ifocus.ifocus.models.Turma;
import com.ifocus.ifocus.service.AuthenticatedUserService;
import com.ifocus.ifocus.service.TurmaService;

@RestController
@RequestMapping({"/turma", "/api/turma"})

public class TurmaController {
     @Autowired
    TurmaService turmaService;

     @Autowired
     AuthenticatedUserService authenticatedUserService;

     @GetMapping({"", "/"})
     public Map<String, Object> buscarDaConta(Authentication authentication) {
       return turmaService.buscarDaConta(authenticatedUserService.requireUser(authentication));
     }

     @GetMapping("/eventos")
     public List<com.ifocus.ifocus.DTO.EventoDTO> listarEventosDaConta(
             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
             Authentication authentication) {
       return turmaService.listarEventosDaConta(
               authenticatedUserService.requireUser(authentication), data, data.plusDays(1));
     }

     @GetMapping("/eventos/mes")
     public List<String> listarDiasComEventosDaConta(
             @RequestParam int ano,
             @RequestParam int mes,
             Authentication authentication) {
       LocalDate inicio = LocalDate.of(ano, mes, 1);
       return turmaService.listarDiasComEventosDaConta(
               authenticatedUserService.requireUser(authentication), inicio, inicio.plusMonths(1));
     }

    @GetMapping("/listar") 
  public List<Turma>Listar(){
    return turmaService.Listar(); 
  }

     @PostMapping ("/cadastrar")
    public TurmaDTO insert (@RequestBody TurmaDTO dto){
        return turmaService.insert(dto);
    }
}
