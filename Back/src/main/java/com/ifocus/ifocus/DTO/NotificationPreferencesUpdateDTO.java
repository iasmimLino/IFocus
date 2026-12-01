package com.ifocus.ifocus.DTO;

import jakarta.validation.constraints.NotNull;

public class NotificationPreferencesUpdateDTO {

    @NotNull private Boolean naoPerturbe;
    @NotNull private Boolean receberNotificacoes;
    @NotNull private Boolean notificacoesPush;
    @NotNull private Boolean notificacoesEmail;
    @NotNull private Boolean lembretes;
    @NotNull private Boolean somNotificacao;

    public Boolean getNaoPerturbe() { return naoPerturbe; }
    public void setNaoPerturbe(Boolean value) { naoPerturbe = value; }
    public Boolean getReceberNotificacoes() { return receberNotificacoes; }
    public void setReceberNotificacoes(Boolean value) { receberNotificacoes = value; }
    public Boolean getNotificacoesPush() { return notificacoesPush; }
    public void setNotificacoesPush(Boolean value) { notificacoesPush = value; }
    public Boolean getNotificacoesEmail() { return notificacoesEmail; }
    public void setNotificacoesEmail(Boolean value) { notificacoesEmail = value; }
    public Boolean getLembretes() { return lembretes; }
    public void setLembretes(Boolean value) { lembretes = value; }
    public Boolean getSomNotificacao() { return somNotificacao; }
    public void setSomNotificacao(Boolean value) { somNotificacao = value; }
}
