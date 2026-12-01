package com.ifocus.ifocus.service;

import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ifocus.ifocus.DTO.CronogramaDTO;
import com.ifocus.ifocus.models.Cronograma;
import com.ifocus.ifocus.models.Turma;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.repository.CronogramaRepository;
import com.ifocus.ifocus.repository.TurmaRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CronogramaService {

    private final CronogramaRepository cronogramaRepository;
    private final TurmaRepository turmaRepository;

    public CronogramaService(CronogramaRepository cronogramaRepository, TurmaRepository turmaRepository) {
        this.cronogramaRepository = cronogramaRepository;
        this.turmaRepository = turmaRepository;
    }
    @Transactional(readOnly = true)
    public List<CronogramaDTO> listar(User usuario) {
        List<Cronograma> list = new ArrayList<>(
                cronogramaRepository.findByUsuario_Id_user(usuario.getId_user()));
        if (usuario.getTurma() != null) {
            list.addAll(cronogramaRepository.findByTurma_Id_turma(usuario.getTurma().getId_turma()));
        }
        return list.stream().map(CronogramaDTO::new).collect(Collectors.toList());
    }
    @Transactional(readOnly= true)
    public List<CronogramaDTO> listarPorTurma(Long idTurma, User usuario){
        if (usuario.getTurma() == null || usuario.getTurma().getId_turma() != idTurma) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Não é permitido acessar o cronograma desta turma.");
        }
        List<Cronograma> list = cronogramaRepository.findByTurma_Id_turma(idTurma);
        return list.stream()
                .map(CronogramaDTO :: new)
                .collect(Collectors.toList());
    }
    @Transactional
    public CronogramaDTO insert(CronogramaDTO dto, User usuario) {
        if (dto.getDataFim().isBefore(dto.getDataInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data final não pode ser anterior à data de início.");
        }

        Cronograma entidade = new Cronograma();
        copiarDtoParaEntidade(dto, entidade, usuario);
        entidade = cronogramaRepository.save(entidade);
        return new CronogramaDTO(entidade);
    }
    @Transactional
    public CronogramaDTO atualizar(Long id, CronogramaDTO dto, User usuario) {
        Cronograma entidade = cronogramaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cronograma não encontrado."));
        verificarAcessoEdicao(entidade, usuario);
        if (dto.getDataFim().isBefore(dto.getDataInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data final não pode ser anterior à data de início.");
        }
        copiarDtoParaEntidade(dto, entidade, usuario);
        entidade = cronogramaRepository.save(entidade);
        return new CronogramaDTO(entidade);
    }
    @Transactional
    public void deletar(Long id, User usuario) {
        Cronograma entidade = cronogramaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cronograma não encontrado."));
        verificarAcessoEdicao(entidade, usuario);
        cronogramaRepository.delete(entidade);
    }
    private void copiarDtoParaEntidade(CronogramaDTO dto, Cronograma entidade, User usuario) {
        entidade.setTitulo(dto.getTitulo());
        entidade.setCargaHoraria(dto.getCargaHoraria());
        entidade.setDataInicio(dto.getDataInicio());
        entidade.setDataFim(dto.getDataFim());
        if (dto.getId_turma() != null) {
            Turma turma = turmaRepository.findById(dto.getId_turma())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Turma não encontrada."));
            verificarMembroDaTurma(turma, usuario);
            verificarPermissaoTurma(turma, usuario);
            entidade.setTurma(turma);
            entidade.setUsuario(null);
        } else {
            entidade.setUsuario(usuario);
            entidade.setTurma(null);
        }
    }
    private void verificarAcessoEdicao(Cronograma cronograma, User usuario) {
        if (cronograma.getTurma() != null) {
            verificarMembroDaTurma(cronograma.getTurma(), usuario);
            verificarPermissaoTurma(cronograma.getTurma(), usuario);
        } else if (cronograma.getUsuario() == null
                || cronograma.getUsuario().getId_user() != usuario.getId_user()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Não é permitido alterar este cronograma.");
        }
    }

    private void verificarMembroDaTurma(Turma turma, User usuario) {
        if (usuario.getTurma() == null || usuario.getTurma().getId_turma() != turma.getId_turma()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Não é permitido acessar esta turma.");
        }
    }

    private void verificarPermissaoTurma(Turma turma, User usuario) {
        boolean ehLider = turma.getLider() != null
                && turma.getLider().getId_user() == usuario.getId_user();
        boolean ehVice = turma.getVice() != null
                && turma.getVice().getId_user() == usuario.getId_user();
        if (!ehLider && !ehVice) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Você não possui permissão para alterar o cronograma da turma.");
        }
    }
}
