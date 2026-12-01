package com.ifocus.ifocus.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.ifocus.ifocus.DTO.EventoDTO;
import com.ifocus.ifocus.models.Atividade_Status;
import com.ifocus.ifocus.models.Evento;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.repository.EventoRepository;

@Service
public class EventoService {
 @Autowired
  private EventoRepository repositoryEvento;

 @Autowired
 private MateriaService materiaService;
 
 @Transactional(readOnly = true)
 public List<Evento> Listar(User usuario) {
   return repositoryEvento.findAllByUserId(usuario.getId_user());
  }


 @Transactional
 public EventoDTO insert(EventoDTO dto, User usuario) {
   materiaService.validarPertenceAoUsuario(dto.getMateriaId(), usuario);
    Evento entidade = new Evento();
    entidade.setNome(dto.getNome());
    entidade.setData(dto.getData());
    entidade.setPrioridade(dto.getPrioridade() != null ? dto.getPrioridade() : false);
   entidade.setUsuario(usuario);
    copiarCamposDoCronograma(dto, entidade);
    entidade = repositoryEvento.save(entidade);
    return new EventoDTO(entidade);
  }

 @Transactional
 public EventoDTO atualizar(Long id, EventoDTO dto, User usuario) {
   materiaService.validarPertenceAoUsuario(dto.getMateriaId(), usuario);
   Evento entidade = repositoryEvento.findByIdAndUserId(id, usuario.getId_user())
       .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado."));
    entidade.setNome(dto.getNome());
    entidade.setData(dto.getData());
    entidade.setPrioridade(dto.getPrioridade() != null ? dto.getPrioridade() : false);
    copiarCamposDoCronograma(dto, entidade);
    return new EventoDTO(repositoryEvento.save(entidade));
  }

  @Transactional
  public EventoDTO atualizarStatusKanban(Long id, Atividade_Status novoStatus, User usuario) {
    Evento evento = repositoryEvento.findByIdAndUserId(id, usuario.getId_user())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado."));
    Atividade_Status statusAtual = evento.getStatusKanban() == null
        ? Atividade_Status.A_FAZER
        : evento.getStatusKanban();
    if (novoStatus == null || !statusAtual.permiteTransicaoPara(novoStatus)) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "O evento só pode ser movido para uma etapa adjacente.");
    }
    evento.setStatusKanban(novoStatus);
    return new EventoDTO(repositoryEvento.save(evento));
  }

  @Transactional
  public void deletar(Long id, User usuario) {
    Evento evento = repositoryEvento.findByIdAndUserId(id, usuario.getId_user())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado."));
    repositoryEvento.delete(evento);
  }

  private void copiarCamposDoCronograma(EventoDTO dto, Evento entidade) {
    entidade.setTipo(dto.getTipo());
    entidade.setDuracaoMinutos(dto.getDuracaoMinutos());
    entidade.setCategoria(dto.getCategoria());
    entidade.setDescricao(dto.getDescricao());
    entidade.setMateriaId(dto.getMateriaId());
    entidade.setNotificar(dto.getNotificar());
    entidade.setInicio(dto.getInicio());
    entidade.setFim(dto.getFim());
  }

  public List<Evento> listarCalendarioSincronizado(Long idUser) {
        return repositoryEvento.findEventosSincronizadosDoUsuario(idUser);
    }

}
