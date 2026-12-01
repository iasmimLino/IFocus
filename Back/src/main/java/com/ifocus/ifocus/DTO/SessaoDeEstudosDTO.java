package com.ifocus.ifocus.DTO;

import com.ifocus.ifocus.models.SessaoDeEstudos;
import java.io.Serializable;
import java.time.Instant;
import java.util.Date;

public class SessaoDeEstudosDTO implements Serializable { 
    private static final long serialVersionUID = 1L;

    private Long id_sessao;
    private Date tempo;
    private Integer etapas;
    private Long idMateria; 
    private Long idAtividade;
    private String tipo;
    private Long duracaoPlanejadaSegundos;
    private Long duracaoConcluidaSegundos;
    private Instant iniciadaEm;
    private Instant concluidaEm;
    private String status;
    private String clientKey;

    public SessaoDeEstudosDTO() {}

    public SessaoDeEstudosDTO(SessaoDeEstudos entity) {
        this.id_sessao = entity.getId_sessao();
        this.tempo = (Date) entity.getTempo();
        this.etapas = entity.getEtapas();
        this.tipo = entity.getTipo();
        this.duracaoPlanejadaSegundos = entity.getDuracaoPlanejadaSegundos();
        this.duracaoConcluidaSegundos = entity.getDuracaoConcluidaSegundos();
        this.iniciadaEm = entity.getIniciadaEm();
        this.concluidaEm = entity.getConcluidaEm();
        this.status = entity.getStatus();
        this.clientKey = entity.getClientKey();
        if (entity.getMateria() != null) {
            this.idMateria = entity.getMateria().getId_materia();
        }
        if (entity.getAtividade() != null) {
            this.idAtividade = entity.getAtividade().getId_atividade();
        }
    } 
    public Long getId_sessao() {
         return id_sessao; 
    }
    public void setId_sessao(Long id_sessao) { 
        this.id_sessao = id_sessao; 
    }
    public Date getTempo() {
         return tempo;
    }
    public void setTempo(Date tempo) {
        this.tempo = tempo;
    }

    public Integer getEtapas() {
         return etapas;
    }
    public void setEtapas(Integer etapas) {
        this.etapas = etapas;
    }

    public Long getIdMateria() {
        return idMateria;
    }
    public void setIdMateria(Long idMateria) {
        this.idMateria = idMateria; 
    }
    public Long getIdAtividade() { return idAtividade; }
    public void setIdAtividade(Long idAtividade) { this.idAtividade = idAtividade; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Long getDuracaoPlanejadaSegundos() { return duracaoPlanejadaSegundos; }
    public void setDuracaoPlanejadaSegundos(Long value) { this.duracaoPlanejadaSegundos = value; }
    public Long getDuracaoConcluidaSegundos() { return duracaoConcluidaSegundos; }
    public void setDuracaoConcluidaSegundos(Long value) { this.duracaoConcluidaSegundos = value; }
    public Instant getIniciadaEm() { return iniciadaEm; }
    public void setIniciadaEm(Instant value) { this.iniciadaEm = value; }
    public Instant getConcluidaEm() { return concluidaEm; }
    public void setConcluidaEm(Instant value) { this.concluidaEm = value; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getClientKey() { return clientKey; }
    public void setClientKey(String clientKey) { this.clientKey = clientKey; }
}