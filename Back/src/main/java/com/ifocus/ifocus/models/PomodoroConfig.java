package com.ifocus.ifocus.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "pomodoro_config", uniqueConstraints = {
        @UniqueConstraint(name = "uk_pomodoro_config_user", columnNames = "id_user")
})
public class PomodoroConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "id_user", nullable = false)
    private User usuario;

    @Column(name = "sessao_atual", nullable = false)
    private Integer sessaoAtual = 1;

    @Column(name = "tempo_foco_segundos", nullable = false)
    private Integer tempoFoco = 1500;

    @Column(name = "tempo_pausa_segundos", nullable = false)
    private Integer tempoRelaxamento = 900;

    private Integer etapas;

    public Long getId() { return id; }
    public User getUsuario() { return usuario; }
    public void setUsuario(User usuario) { this.usuario = usuario; }
    public Integer getSessaoAtual() { return sessaoAtual; }
    public void setSessaoAtual(Integer sessaoAtual) { this.sessaoAtual = sessaoAtual; }
    public Integer getTempoFoco() { return tempoFoco; }
    public void setTempoFoco(Integer tempoFoco) { this.tempoFoco = tempoFoco; }
    public Integer getTempoRelaxamento() { return tempoRelaxamento; }
    public void setTempoRelaxamento(Integer tempoRelaxamento) { this.tempoRelaxamento = tempoRelaxamento; }
    public Integer getEtapas() { return etapas; }
    public void setEtapas(Integer etapas) { this.etapas = etapas; }
}
