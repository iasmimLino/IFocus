package com.ifocus.ifocus.DTO;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class PomodoroSessionRequestDTO {

    @NotBlank
    @Pattern(regexp = "FOCO|PAUSA")
    private String tipo;

    @NotNull
    @Positive
    private Long duracaoPlanejadaSegundos;

    @NotNull
    @Positive
    private Long duracaoConcluidaSegundos;

    private Instant iniciadaEm;
    private Long materiaId;
    private Long atividadeId;
    @NotBlank
    @Size(max = 120)
    private String clientKey;

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Long getDuracaoPlanejadaSegundos() { return duracaoPlanejadaSegundos; }
    public void setDuracaoPlanejadaSegundos(Long duracaoPlanejadaSegundos) { this.duracaoPlanejadaSegundos = duracaoPlanejadaSegundos; }
    public Long getDuracaoConcluidaSegundos() { return duracaoConcluidaSegundos; }
    public void setDuracaoConcluidaSegundos(Long duracaoConcluidaSegundos) { this.duracaoConcluidaSegundos = duracaoConcluidaSegundos; }
    public Instant getIniciadaEm() { return iniciadaEm; }
    public void setIniciadaEm(Instant iniciadaEm) { this.iniciadaEm = iniciadaEm; }
    public Long getMateriaId() { return materiaId; }
    public void setMateriaId(Long materiaId) { this.materiaId = materiaId; }
    public Long getAtividadeId() { return atividadeId; }
    public void setAtividadeId(Long atividadeId) { this.atividadeId = atividadeId; }
    public String getClientKey() { return clientKey; }
    public void setClientKey(String clientKey) { this.clientKey = clientKey; }
}
