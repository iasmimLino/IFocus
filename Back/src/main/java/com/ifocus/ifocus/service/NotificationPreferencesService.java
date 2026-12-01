package com.ifocus.ifocus.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifocus.ifocus.DTO.NotificationPreferencesDTO;
import com.ifocus.ifocus.DTO.NotificationPreferencesUpdateDTO;
import com.ifocus.ifocus.models.NotificationPreferences;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.repository.NotificationPreferencesRepository;

@Service
public class NotificationPreferencesService {

    private final NotificationPreferencesRepository repository;

    public NotificationPreferencesService(NotificationPreferencesRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public NotificationPreferencesDTO buscar(User user) {
        return new NotificationPreferencesDTO(obterOuCriar(user));
    }

    @Transactional
    public NotificationPreferencesDTO atualizar(User user, NotificationPreferencesUpdateDTO request) {
        NotificationPreferences preferences = obterOuCriar(user);
        preferences.setNaoPerturbe(request.getNaoPerturbe());
        preferences.setReceberNotificacoes(request.getReceberNotificacoes());
        preferences.setNotificacoesPush(request.getNotificacoesPush());
        preferences.setNotificacoesEmail(request.getNotificacoesEmail());
        preferences.setLembretes(request.getLembretes());
        preferences.setSomNotificacao(request.getSomNotificacao());
        return new NotificationPreferencesDTO(repository.save(preferences));
    }

    private NotificationPreferences obterOuCriar(User user) {
        return repository.findByUserId(user.getId_user()).orElseGet(() -> {
            NotificationPreferences preferences = new NotificationPreferences();
            preferences.setUsuario(user);
            return repository.save(preferences);
        });
    }
}
