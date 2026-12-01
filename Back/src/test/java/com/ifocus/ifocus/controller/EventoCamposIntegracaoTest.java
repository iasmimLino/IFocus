package com.ifocus.ifocus.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ifocus.ifocus.models.Evento;
import com.ifocus.ifocus.repository.EventoRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;

@SpringBootTest
@AutoConfigureMockMvc
class EventoCamposIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventoRepository eventoRepository;

    private String studentToken;

    @BeforeEach
    void limparEventosEAutenticarUsuario() throws Exception {
        eventoRepository.deleteAll();
        String email = "eventos-" + UUID.randomUUID() + "@ifocus.invalid";
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Teste de eventos","email":"%s","senha":"FocusTest2026"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        studentToken = JsonPath.parse(response).read("$.token", String.class);
    }

    @Test
    void criaEventoPersistindoTipoEDuracao() throws Exception {
        mockMvc.perform(post("/api/eventos")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Revisão de teste",
                                  "data": "2026-11-29",
                                  "tipo": "Prova",
                                  "duracaoMinutos": 45,
                                  "categoria": "Escola",
                                  "descricao": "Revisar o conteúdo",
                                  "inicio": "14:00",
                                  "fim": "14:45",
                                  "notificar": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Prova"))
                .andExpect(jsonPath("$.duracaoMinutos").value(45));

        Evento salvo = eventoRepository.findAll().get(0);
        assertEquals("Prova", salvo.getTipo());
        assertEquals(45L, salvo.getDuracaoMinutos());

        mockMvc.perform(get("/api/eventos")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("Prova"))
                .andExpect(jsonPath("$[0].duracaoMinutos").value(45));
    }

    @Test
    void estadoKanbanDoEventoPersisteEPermiteSomenteEtapasAdjacentes() throws Exception {
        String response = mockMvc.perform(post("/api/eventos")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Prova de teste","data":"2026-12-01","prioridade":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusKanban").value("A_FAZER"))
                .andReturn().getResponse().getContentAsString();
        long eventoId = ((Number) JsonPath.parse(response).read("$.id_evento")).longValue();

        mockMvc.perform(patch("/api/eventos/{id}/status", eventoId)
                        .header("Authorization", "Bearer " + studentToken)
                        .param("novoStatus", "FEITA"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/eventos/{id}/status", eventoId)
                        .header("Authorization", "Bearer " + studentToken)
                        .param("novoStatus", "FAZENDO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusKanban").value("FAZENDO"));
        mockMvc.perform(patch("/api/eventos/{id}/status", eventoId)
                        .header("Authorization", "Bearer " + studentToken)
                        .param("novoStatus", "FEITA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusKanban").value("FEITA"));
        mockMvc.perform(patch("/api/eventos/{id}/status", eventoId)
                        .header("Authorization", "Bearer " + studentToken)
                        .param("novoStatus", "FAZENDO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusKanban").value("FAZENDO"));

        String otherResponse = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Outra conta","email":"evento-isolado-%s@ifocus.invalid","senha":"FocusTest2026"}
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String otherToken = JsonPath.parse(otherResponse).read("$.token", String.class);
        mockMvc.perform(patch("/api/eventos/{id}/status", eventoId)
                        .header("Authorization", "Bearer " + otherToken)
                        .param("novoStatus", "FEITA"))
                .andExpect(status().isNotFound());
    }
}
