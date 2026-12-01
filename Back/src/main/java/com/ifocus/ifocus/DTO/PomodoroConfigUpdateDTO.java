package com.ifocus.ifocus.DTO;

import jakarta.validation.constraints.Min;

public class PomodoroConfigUpdateDTO {

    @Min(1)
    private Integer tempoFoco;

    @Min(1)
    private Integer tempoRelaxamento;

    @Min(1)
    private Integer etapas;

    public Integer getTempoFoco() { return tempoFoco; }
    public void setTempoFoco(Integer tempoFoco) { this.tempoFoco = tempoFoco; }
    public Integer getTempoRelaxamento() { return tempoRelaxamento; }
    public void setTempoRelaxamento(Integer tempoRelaxamento) { this.tempoRelaxamento = tempoRelaxamento; }
    public Integer getEtapas() { return etapas; }
    public void setEtapas(Integer etapas) { this.etapas = etapas; }
}
