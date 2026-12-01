package com.ifocus.ifocus.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ifocus.ifocus.repository.SessaoDeEstudosRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PomodoroApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SessaoDeEstudosRepository sessaoRepository;

    @Test
    void configuracaoConclusaoEstatisticasEIsolamentoSaoPersistidos() throws Exception {
        String sufixo = java.util.UUID.randomUUID().toString();
        String tokenA = registrar("pomodoro-a-" + sufixo + "@ifocus.invalid");
        String tokenB = registrar("pomodoro-b-" + sufixo + "@ifocus.invalid");

        mockMvc.perform(get("/api/sessoes/config"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/sessoes/config").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessaoAtual").value(1))
                .andExpect(jsonPath("$.tempoFoco").value(1500));

        mockMvc.perform(put("/api/sessoes/config")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tempoFoco\":600,\"tempoRelaxamento\":300,\"etapas\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tempoFoco").value(600));

        mockMvc.perform(get("/api/sessoes/config").header("Authorization", "Bearer " + tokenA))
                .andExpect(jsonPath("$.tempoFoco").value(600))
                .andExpect(jsonPath("$.etapas").value(4));
        mockMvc.perform(get("/api/sessoes/config").header("Authorization", "Bearer " + tokenB))
                .andExpect(jsonPath("$.tempoFoco").value(1500))
                .andExpect(jsonPath("$.etapas").value(org.hamcrest.Matchers.nullValue()));

        String materiaResponse = mockMvc.perform(post("/api/materias")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Biologia\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long materiaId = ((Number) JsonPath.parse(materiaResponse).read("$.id")).longValue();

        String registro = """
                {"tipo":"FOCO","duracaoPlanejadaSegundos":1200,"duracaoConcluidaSegundos":1200,"materiaId":%d,"clientKey":"%s-1-1"}
                """.formatted(materiaId, sufixo);
        mockMvc.perform(post("/api/sessoes/estudos")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONCLUIDA"))
                .andExpect(jsonPath("$.idMateria").value(materiaId));

        mockMvc.perform(post("/api/sessoes/estudos")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro))
                .andExpect(status().isCreated());

        long userId = sessaoRepository.findAll().stream()
                .filter(sessao -> sessao.getClientKey().equals(sufixo + "-1-1"))
                .findFirst().orElseThrow().getUsuario().getId_user();
        assertEquals(1, sessaoRepository.findAllByUserId(userId).size());

        mockMvc.perform(post("/api/sessoes/estudos")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tipo":"FOCO","duracaoPlanejadaSegundos":600,"duracaoConcluidaSegundos":600,"clientKey":"%s-1-2"}
                                """.formatted(sufixo)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/estatisticas")
                        .header("Authorization", "Bearer " + tokenA)
                        .param("periodo", "1d"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.materias[0].nome").value("Biologia"))
                .andExpect(jsonPath("$.materias[0].totalHr").value("0:20:00"))
                .andExpect(jsonPath("$.materias[0].serie.length()").value(7))
                .andExpect(jsonPath("$.materias[1].nome").value("Sem matéria"))
                .andExpect(jsonPath("$.materias[1].totalHr").value("0:10:00"));

        mockMvc.perform(get("/api/sessoes")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/estatisticas")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.materias").isEmpty());

        mockMvc.perform(get("/api/notificacoes"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/notificacoes")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        String preferencias = """
                {"naoPerturbe":false,"receberNotificacoes":true,"notificacoesPush":false,"notificacoesEmail":true,"lembretes":true,"somNotificacao":false}
                """;
        mockMvc.perform(put("/api/notificacoes/config")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(preferencias))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.naoPerturbe").value(false))
                .andExpect(jsonPath("$.notificacoesPush").value(false));
        mockMvc.perform(get("/api/notificacoes/config")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.somNotificacao").value(false));
        mockMvc.perform(get("/api/notificacoes/config")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.naoPerturbe").value(true));
    }

    private String registrar(String email) throws Exception {
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Conta Pomodoro","email":"%s","senha":"FocusTest2026"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.parse(response).read("$.token", String.class);
    }
}
