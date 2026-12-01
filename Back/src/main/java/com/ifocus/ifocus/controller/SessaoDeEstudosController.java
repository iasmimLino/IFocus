package com.ifocus.ifocus.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ifocus.ifocus.DTO.PomodoroConfigDTO;
import com.ifocus.ifocus.DTO.PomodoroConfigUpdateDTO;
import com.ifocus.ifocus.DTO.PomodoroSessionRequestDTO;
import com.ifocus.ifocus.DTO.SessaoDeEstudosDTO;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.service.AuthenticatedUserService;
import com.ifocus.ifocus.service.PomodoroConfigService;
import com.ifocus.ifocus.service.SessaoDeEstudosService;

import jakarta.validation.Valid;

@RestController
@RequestMapping({"/sessaodeestudos", "/api/sessoes"})
public class SessaoDeEstudosController {

    private final SessaoDeEstudosService sessoesService;
    private final PomodoroConfigService configService;
    private final AuthenticatedUserService authenticatedUserService;

    public SessaoDeEstudosController(
            SessaoDeEstudosService sessoesService,
            PomodoroConfigService configService,
            AuthenticatedUserService authenticatedUserService) {
        this.sessoesService = sessoesService;
        this.configService = configService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping({"/listar", ""})
    public List<SessaoDeEstudosDTO> listar(Authentication authentication) {
        return sessoesService.Listar(usuario(authentication));
    }

    @PostMapping("/cadastrar")
    public SessaoDeEstudosDTO cadastrar(
            @RequestBody SessaoDeEstudosDTO dto,
            Authentication authentication) {
        return sessoesService.insert(dto, usuario(authentication));
    }

    @GetMapping("/config")
    public PomodoroConfigDTO buscarConfig(Authentication authentication) {
        return configService.buscar(usuario(authentication));
    }

    @PutMapping("/config")
    public PomodoroConfigDTO atualizarConfig(
            @Valid @RequestBody PomodoroConfigUpdateDTO request,
            Authentication authentication) {
        return configService.atualizar(usuario(authentication), request);
    }

    @PostMapping("/nova")
    public PomodoroConfigDTO iniciarNova(Authentication authentication) {
        return configService.iniciarNova(usuario(authentication));
    }

    @PostMapping("/estudos")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public SessaoDeEstudosDTO registrarConclusao(
            @Valid @RequestBody PomodoroSessionRequestDTO request,
            Authentication authentication) {
        return sessoesService.registrarConclusao(request, usuario(authentication));
    }

    @GetMapping("/grafico/progresso")
    public List<Map<String, Object>> getGraficoProgresso(Authentication authentication) {
        return sessoesService.obterProgressoDiario(usuario(authentication));
    }

    @GetMapping("/grafico/resumo")
    public Map<String, Object> getResumoGeral(Authentication authentication) {
        return sessoesService.obterResumoGeral(usuario(authentication));
    }

    @GetMapping("/grafico/materia")
    public List<Map<String, Object>> getGraficoMateria(Authentication authentication) {
        return sessoesService.obterTempoPorMateria(usuario(authentication));
    }

    @GetMapping("/horarios-sugeridos")
    public List<String> getHorariosSugeridos(Authentication authentication) {
        return sessoesService.sugerirHorariosVagos(usuario(authentication));
    }

    private User usuario(Authentication authentication) {
        return authenticatedUserService.requireUser(authentication);
    }
}

