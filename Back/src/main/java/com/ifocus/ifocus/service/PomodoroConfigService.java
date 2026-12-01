package com.ifocus.ifocus.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ifocus.ifocus.DTO.PomodoroConfigDTO;
import com.ifocus.ifocus.DTO.PomodoroConfigUpdateDTO;
import com.ifocus.ifocus.models.PomodoroConfig;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.repository.PomodoroConfigRepository;

@Service
public class PomodoroConfigService {

    private final PomodoroConfigRepository configRepository;

    public PomodoroConfigService(PomodoroConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    @Transactional
    public PomodoroConfigDTO buscar(User usuario) {
        return new PomodoroConfigDTO(obterOuCriar(usuario));
    }

    @Transactional
    public PomodoroConfigDTO atualizar(User usuario, PomodoroConfigUpdateDTO request) {
        if (request.getTempoFoco() == null || request.getTempoFoco() <= 0
                || request.getTempoRelaxamento() == null || request.getTempoRelaxamento() <= 0
                || (request.getEtapas() != null && request.getEtapas() <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe tempos e etapas válidos.");
        }

        PomodoroConfig config = obterOuCriar(usuario);
        config.setTempoFoco(request.getTempoFoco());
        config.setTempoRelaxamento(request.getTempoRelaxamento());
        config.setEtapas(request.getEtapas());
        return new PomodoroConfigDTO(configRepository.save(config));
    }

    @Transactional
    public PomodoroConfigDTO iniciarNova(User usuario) {
        PomodoroConfig config = obterOuCriar(usuario);
        config.setSessaoAtual(config.getSessaoAtual() + 1);
        return new PomodoroConfigDTO(configRepository.save(config));
    }

    private PomodoroConfig obterOuCriar(User usuario) {
        return configRepository.findByUserId(usuario.getId_user()).orElseGet(() -> {
            PomodoroConfig config = new PomodoroConfig();
            config.setUsuario(usuario);
            return configRepository.save(config);
        });
    }
}
