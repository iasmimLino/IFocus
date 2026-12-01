package com.ifocus.ifocus.models;

import java.io.Serializable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "sessao_de_estudos", uniqueConstraints = {
  @UniqueConstraint(name = "uk_study_session_client_key", columnNames = {"id_user", "client_key"})
})
public class SessaoDeEstudos implements Serializable{ // serializa a classe oara import regras de negocios web
  private static final long serialVersionUID = 1L; // versão da classe para controle de serialização
  @Id //identificador para o banco de dados
  @GeneratedValue (strategy = GenerationType.IDENTITY) // gera o ID automaticametne
  private long id_sessao;
 
  @Column(nullable = false)
  private Date tempo;

  @Column(nullable = false)
  private Integer etapas;

  @ManyToOne
  @JoinColumn(name = "id_materia")
  private Materia materia;

  @ManyToOne
  @JoinColumn(name = "id_user")
  private User usuario;

  @ManyToOne
  @JoinColumn(name = "id_atividade")
  private Atividade atividade;

  @Column(name = "tipo_sessao", length = 20)
  private String tipo;

  @Column(name = "duracao_planejada_segundos")
  private Long duracaoPlanejadaSegundos;

  @Column(name = "duracao_concluida_segundos")
  private Long duracaoConcluidaSegundos;

  @Column(name = "iniciada_em")
  private Instant iniciadaEm;

  @Column(name = "concluida_em")
  private Instant concluidaEm;

  @Column(name = "status_sessao", length = 20)
  private String status;

  @Column(name = "client_key", length = 120)
  private String clientKey;
}