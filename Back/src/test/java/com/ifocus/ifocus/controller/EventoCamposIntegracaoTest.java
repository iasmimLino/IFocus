package com.ifocus.ifocus.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ifocus.ifocus.models.Evento;
import com.ifocus.ifocus.repository.EventoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class EventoCamposIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventoRepository eventoRepository;

    @BeforeEach
    void limparEventos() {
        eventoRepository.deleteAll();
    }

    @Test
    void criaEventoPersistindoTipoEDuracao() throws Exception {
        mockMvc.perform(post("/api/eventos")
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

        mockMvc.perform(get("/api/eventos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("Prova"))
                .andExpect(jsonPath("$[0].duracaoMinutos").value(45));
    }
}
