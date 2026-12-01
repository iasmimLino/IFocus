package com.ifocus.ifocus.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AtividadeKanbanIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listaTodasAsEtapasEMovimentaTarefaPersistindoStatusAdjacentes() throws Exception {
        String sufixo = java.util.UUID.randomUUID().toString();
        String token = registrar("kanban-" + sufixo + "@ifocus.invalid");
        long tarefaId = criarAtividade(token, "Tarefa A Fazer", "A_FAZER");
        criarAtividade(token, "Tarefa Em Progresso", "FAZENDO");
        criarAtividade(token, "Tarefa Concluída", "FEITA");

        mockMvc.perform(get("/api/atividade/listar")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.titulo == 'Tarefa A Fazer')].status")
                        .value(org.hamcrest.Matchers.contains("A_FAZER")))
                .andExpect(jsonPath("$[?(@.titulo == 'Tarefa Em Progresso')].status")
                        .value(org.hamcrest.Matchers.contains("FAZENDO")))
                .andExpect(jsonPath("$[?(@.titulo == 'Tarefa Concluída')].status")
                        .value(org.hamcrest.Matchers.contains("FEITA")));

        mockMvc.perform(patch("/api/atividade/{id}/status", tarefaId)
                        .header("Authorization", "Bearer " + token)
                        .param("novoStatus", "FEITA"))
                .andExpect(status().isBadRequest());

        mover(tarefaId, token, "FAZENDO");
        mover(tarefaId, token, "A_FAZER");
        mover(tarefaId, token, "FAZENDO");
        mover(tarefaId, token, "FEITA");
        mover(tarefaId, token, "FAZENDO");

        mockMvc.perform(get("/api/atividade/listar")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.titulo == 'Tarefa A Fazer')].status")
                        .value(org.hamcrest.Matchers.contains("FAZENDO")));
    }

    private long criarAtividade(String token, String titulo, String status) throws Exception {
        String response = mockMvc.perform(post("/api/atividade/cadastrar")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo":"%s",
                                  "tipo_de_atividade":"Atividade",
                                  "prazo":"2026-12-01",
                                  "disciplina":"Geral",
                                  "prioridade":false,
                                  "status":"%s"
                                }
                                """.formatted(titulo, status)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.parse(response).read("$.id_atividade")).longValue();
    }

    private void mover(long tarefaId, String token, String status) throws Exception {
        mockMvc.perform(patch("/api/atividade/{id}/status", tarefaId)
                        .header("Authorization", "Bearer " + token)
                        .param("novoStatus", status))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(status));
    }

    private String registrar(String email) throws Exception {
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Conta Kanban","email":"%s","senha":"FocusTest2026"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.parse(response).read("$.token", String.class);
    }
}
