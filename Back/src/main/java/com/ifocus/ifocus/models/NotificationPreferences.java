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
@Table(name = "notification_preferences", uniqueConstraints = {
        @UniqueConstraint(name = "uk_notification_preferences_user", columnNames = "id_user")
})
public class NotificationPreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "id_user", nullable = false)
    private User usuario;

    @Column(name = "nao_perturbe", nullable = false)
    private boolean naoPerturbe = true;

    @Column(name = "receber_notificacoes", nullable = false)
    private boolean receberNotificacoes = true;

    @Column(name = "notificacoes_push", nullable = false)
    private boolean notificacoesPush = true;

    @Column(name = "notificacoes_email", nullable = false)
    private boolean notificacoesEmail = true;

    @Column(nullable = false)
    private boolean lembretes = true;

    @Column(name = "som_notificacao", nullable = false)
    private boolean somNotificacao = true;

    public Long getId() { return id; }
    public User getUsuario() { return usuario; }
    public void setUsuario(User usuario) { this.usuario = usuario; }
    public boolean isNaoPerturbe() { return naoPerturbe; }
    public void setNaoPerturbe(boolean value) { naoPerturbe = value; }
    public boolean isReceberNotificacoes() { return receberNotificacoes; }
    public void setReceberNotificacoes(boolean value) { receberNotificacoes = value; }
    public boolean isNotificacoesPush() { return notificacoesPush; }
    public void setNotificacoesPush(boolean value) { notificacoesPush = value; }
    public boolean isNotificacoesEmail() { return notificacoesEmail; }
    public void setNotificacoesEmail(boolean value) { notificacoesEmail = value; }
    public boolean isLembretes() { return lembretes; }
    public void setLembretes(boolean value) { lembretes = value; }
    public boolean isSomNotificacao() { return somNotificacao; }
    public void setSomNotificacao(boolean value) { somNotificacao = value; }
}
