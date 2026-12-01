package com.ifocus.ifocus.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ifocus.ifocus.DTO.MateriaDTO;
import com.ifocus.ifocus.DTO.MateriaRequestDTO;
import com.ifocus.ifocus.models.Materia;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.repository.MateriaRepository;

@Service
public class MateriaService {

    private final MateriaRepository materiaRepository;

    public MateriaService(MateriaRepository materiaRepository) {
        this.materiaRepository = materiaRepository;
    }

    @Transactional(readOnly = true)
    public List<MateriaDTO> listar(User usuario) {
        return materiaRepository.findAllByUserId(usuario.getId_user()).stream()
                .map(MateriaDTO::new)
                .toList();
    }

    @Transactional
    public MateriaDTO criar(MateriaRequestDTO request, User usuario) {
        String nome = request.getNome().trim();
        if (materiaRepository.findByUserIdAndNomeIgnoreCase(usuario.getId_user(), nome).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Essa matéria já está cadastrada.");
        }

        Materia materia = new Materia();
        materia.setNome(nome);
        materia.setUsuario(usuario);
        return new MateriaDTO(materiaRepository.saveAndFlush(materia));
    }

    @Transactional(readOnly = true)
    public void validarPertenceAoUsuario(Long materiaId, User usuario) {
        if (materiaId != null && materiaRepository.findByIdAndUserId(materiaId, usuario.getId_user()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A matéria selecionada não pertence a esta conta.");
        }
    }

    @Transactional(readOnly = true)
    public Materia buscarEntidade(Long materiaId, User usuario) {
        return materiaRepository.findByIdAndUserId(materiaId, usuario.getId_user())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "A matéria selecionada não pertence a esta conta."));
    }
}
