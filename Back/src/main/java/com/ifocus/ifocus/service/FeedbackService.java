package com.ifocus.ifocus.service;

import com.ifocus.ifocus.DTO.FeedbackDTO;
import com.ifocus.ifocus.models.Feedback;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository repositoryFeedback;

    public List<FeedbackDTO> Listar() {
        return repositoryFeedback.findAll().stream().map(FeedbackDTO::new).toList();
    }

    public FeedbackDTO insert(FeedbackDTO dto, User usuario) {
        if (dto == null || dto.getTipo() == null || dto.getTipo().isBlank()
                || dto.getMensagem() == null || dto.getMensagem().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo e mensagem são obrigatórios.");
        }
        if (dto.getMensagem().length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A mensagem deve ter no máximo 1000 caracteres.");
        }

        Feedback entidade = new Feedback();
        entidade.setTipo(dto.getTipo().trim());
        entidade.setMensagem(dto.getMensagem().trim());
        entidade.setDataEnvio(LocalDateTime.now());
        entidade.setUsuario(usuario);

        entidade = repositoryFeedback.save(entidade);
        return new FeedbackDTO(entidade);
    }
}
