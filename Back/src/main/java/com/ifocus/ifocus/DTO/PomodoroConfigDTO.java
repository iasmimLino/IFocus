package com.ifocus.ifocus.DTO;

import com.ifocus.ifocus.models.PomodoroConfig;

public class PomodoroConfigDTO {

    private final Integer sessaoAtual;
    private final Integer tempoFoco;
    private final Integer tempoRelaxamento;
    private final Integer etapas;

    public PomodoroConfigDTO(PomodoroConfig config) {
        this.sessaoAtual = config.getSessaoAtual();
        this.tempoFoco = config.getTempoFoco();
        this.tempoRelaxamento = config.getTempoRelaxamento();
        this.etapas = config.getEtapas();
    }

    public Integer getSessaoAtual() { return sessaoAtual; }
    public Integer getTempoFoco() { return tempoFoco; }
    public Integer getTempoRelaxamento() { return tempoRelaxamento; }
    public Integer getEtapas() { return etapas; }
}
