package com.ifocus.ifocus.DTO;

import com.ifocus.ifocus.models.NotificationPreferences;

public class NotificationPreferencesDTO {

    private final boolean naoPerturbe;
    private final boolean receberNotificacoes;
    private final boolean notificacoesPush;
    private final boolean notificacoesEmail;
    private final boolean lembretes;
    private final boolean somNotificacao;

    public NotificationPreferencesDTO(NotificationPreferences preferences) {
        naoPerturbe = preferences.isNaoPerturbe();
        receberNotificacoes = preferences.isReceberNotificacoes();
        notificacoesPush = preferences.isNotificacoesPush();
        notificacoesEmail = preferences.isNotificacoesEmail();
        lembretes = preferences.isLembretes();
        somNotificacao = preferences.isSomNotificacao();
    }

    public boolean isNaoPerturbe() { return naoPerturbe; }
    public boolean isReceberNotificacoes() { return receberNotificacoes; }
    public boolean isNotificacoesPush() { return notificacoesPush; }
    public boolean isNotificacoesEmail() { return notificacoesEmail; }
    public boolean isLembretes() { return lembretes; }
    public boolean isSomNotificacao() { return somNotificacao; }
}
