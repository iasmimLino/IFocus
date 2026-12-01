package com.ifocus.ifocus.service;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ifocus.ifocus.DTO.UserProfileDTO;
import com.ifocus.ifocus.DTO.UserProfileUpdateDTO;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.repository.UserRepository;

@Service
public class UserProfileService {

    private final UserRepository userRepository;

    public UserProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserProfileDTO buscar(User user) {
        return new UserProfileDTO(user);
    }

    @Transactional
    public UserProfileDTO atualizar(User user, UserProfileUpdateDTO request) {
        if (request.getNomeCompleto() != null) {
            if (request.getNomeCompleto().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome não pode ficar vazio.");
            }
            user.setNome(request.getNomeCompleto().trim());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
            userRepository.findByEmailIgnoreCase(email)
                    .filter(existing -> existing.getId_user() != user.getId_user())
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Este e-mail já está cadastrado.");
                    });
            user.setEmail(email);
        }
        if (request.getPais() != null) user.setPais(valorOpcional(request.getPais()));
        if (request.getCidade() != null) user.setCidade(valorOpcional(request.getCidade()));
        if (request.getCurso() != null) user.setCurso(valorOpcional(request.getCurso()));
        if (request.getCampus() != null) user.setCampus(valorOpcional(request.getCampus()));
        if (request.getAnoSerie() != null) user.setAnoSerie(valorOpcional(request.getAnoSerie()));

        try {
            return new UserProfileDTO(userRepository.saveAndFlush(user));
        } catch (org.springframework.dao.DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este e-mail já está cadastrado.");
        }
    }

    private String valorOpcional(String value) {
        return value.isBlank() ? null : value.trim();
    }
}
