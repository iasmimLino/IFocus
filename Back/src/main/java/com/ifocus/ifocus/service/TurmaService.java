package com.ifocus.ifocus.service;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ifocus.ifocus.DTO.TurmaDTO;
import com.ifocus.ifocus.DTO.EventoDTO;
import com.ifocus.ifocus.models.Evento;
import com.ifocus.ifocus.models.Turma;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.repository.EventoRepository;
import com.ifocus.ifocus.repository.TurmaRepository;

@Service
public class TurmaService {
@Autowired
  private TurmaRepository repositoryTurma;

@Autowired
private EventoRepository eventoRepository;
 
  public List<Turma> Listar() {
    List<Turma> turmas = repositoryTurma.findAll();
    return turmas;
  }


  public TurmaDTO insert(TurmaDTO dto) {
    Turma entidade = new Turma();
    entidade.setAno(dto.getAno());
    entidade.setCurso(dto.getCurso());
    entidade = repositoryTurma.save(entidade);
    return new TurmaDTO(entidade);
  }

  @Transactional(readOnly = true)
  public Map<String, Object> buscarDaConta(User usuario) {
    Turma turma = usuario.getTurma();
    if (turma == null) return null;

    Map<String, Object> dados = new HashMap<>();
    dados.put("id", turma.getId_turma());
    dados.put("ano", turma.getAno());
    dados.put("curso", turma.getCurso());
    dados.put("nome", "Turma " + turma.getAno() + " · Curso " + turma.getCurso());
    return dados;
  }

  @Transactional(readOnly = true)
  public List<EventoDTO> listarEventosDaConta(User usuario, LocalDate inicio, LocalDate fim) {
    Turma turma = usuario.getTurma();
    if (turma == null) return List.of();

    Date inicioDate = Date.from(inicio.atStartOfDay(ZoneOffset.UTC).toInstant());
    Date fimDate = Date.from(fim.atStartOfDay(ZoneOffset.UTC).toInstant());
    return eventoRepository.findByTurmaIdAndDataRange(turma.getId_turma(), inicioDate, fimDate).stream()
            .map(EventoDTO::new)
            .toList();
  }

  @Transactional(readOnly = true)
  public List<String> listarDiasComEventosDaConta(User usuario, LocalDate inicio, LocalDate fim) {
    List<String> dias = new ArrayList<>();
    for (EventoDTO evento : listarEventosDaConta(usuario, inicio, fim)) {
      if (evento.getData() != null) {
        String dia = evento.getData().toInstant().atZone(ZoneOffset.UTC).toLocalDate().toString();
        if (!dias.contains(dia)) dias.add(dia);
      }
    }
    return dias;
  }

}