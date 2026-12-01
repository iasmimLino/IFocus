package com.ifocus.ifocus.DTO;

import com.ifocus.ifocus.models.Evento;
import com.ifocus.ifocus.models.Atividade_Status;
import java.io.Serializable;
import java.util.Date;

public class EventoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id_evento;
    private Date data;
    private Boolean prioridade;
    private String nome;
    private String tipo;
    private Long duracaoMinutos;
    private String categoria;
    private String descricao;
    private Long materiaId;
    private Boolean notificar;
    private String inicio;
    private String fim;
    private Atividade_Status statusKanban;
    private Long idTurma;
    private Long idUsuario;

    public EventoDTO() {
    }

    public EventoDTO(Evento entity) {
        this.id_evento = entity.getId_evento();
        this.data = entity.getData();
        this.prioridade = entity.getPrioridade();
        this.nome = entity.getNome();
        this.tipo = entity.getTipo();
        this.duracaoMinutos = entity.getDuracaoMinutos();
        this.categoria = entity.getCategoria();
        this.descricao = entity.getDescricao();
        this.materiaId = entity.getMateriaId();
        this.notificar = entity.getNotificar();
        this.inicio = entity.getInicio();
        this.fim = entity.getFim();
        this.statusKanban = entity.getStatusKanban() == null
                ? Atividade_Status.A_FAZER
                : entity.getStatusKanban();
        if (entity.getTurma() != null) {
            this.idTurma = entity.getTurma().getId_turma();
        }
        if (entity.getUsuario() != null) {
            this.idUsuario = entity.getUsuario().getId_user();
        }
    }
    public Long getId_evento() { return id_evento; }
    public void setId_evento(Long id_evento) { this.id_evento = id_evento; }

    public Date getData() { return data; }
    public void setData(Date data) { this.data = data; }

    public Boolean getPrioridade() { return prioridade; }
    public void setPrioridade(Boolean prioridade) { this.prioridade = prioridade; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Long getDuracaoMinutos() { return duracaoMinutos; }
    public void setDuracaoMinutos(Long duracaoMinutos) { this.duracaoMinutos = duracaoMinutos; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Long getMateriaId() { return materiaId; }
    public void setMateriaId(Long materiaId) { this.materiaId = materiaId; }

    public Boolean getNotificar() { return notificar; }
    public void setNotificar(Boolean notificar) { this.notificar = notificar; }

    public String getInicio() { return inicio; }
    public void setInicio(String inicio) { this.inicio = inicio; }

    public String getFim() { return fim; }
    public void setFim(String fim) { this.fim = fim; }

    public Atividade_Status getStatusKanban() { return statusKanban; }
    public void setStatusKanban(Atividade_Status statusKanban) { this.statusKanban = statusKanban; }

    public Long getIdTurma() { return idTurma; }
    public void setIdTurma(Long idTurma) { this.idTurma = idTurma; }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }
}