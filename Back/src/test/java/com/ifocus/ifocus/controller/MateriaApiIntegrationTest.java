package com.ifocus.ifocus.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ifocus.ifocus.models.Evento;
import com.ifocus.ifocus.repository.EventoRepository;
import com.ifocus.ifocus.repository.MateriaRepository;
import com.ifocus.ifocus.repository.SessaoDeEstudosRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MateriaApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private MateriaRepository materiaRepository;

    @Autowired
    private SessaoDeEstudosRepository sessaoRepository;

    private String studentToken;

    @BeforeEach
    void prepararBancoEAutenticacao() throws Exception {
        eventoRepository.deleteAll();
        sessaoRepository.deleteAll();
        materiaRepository.deleteAll();
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Teste de matérias","email":"materias-%s@ifocus.invalid","senha":"FocusTest2026"}
                                """.formatted(java.util.UUID.randomUUID())))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        studentToken = JsonPath.parse(response).read("$.token", String.class);
    }

    @Test
    void materiaCriadaApareceNaListaEPodeSerVinculadaAoEvento() throws Exception {
        String response = mockMvc.perform(post("/api/materias")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Matemática\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Matemática"))
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long materiaId = ((Number) JsonPath.parse(response).read("$.id")).longValue();

        mockMvc.perform(get("/api/materias")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(materiaId))
                .andExpect(jsonPath("$[0].nome").value("Matemática"));

        mockMvc.perform(post("/api/eventos")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Prova de matemática","data":"2026-12-01","prioridade":false,"materiaId":%d}
                                """.formatted(materiaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.materiaId").value(materiaId));

        Evento salvo = eventoRepository.findAll().get(0);
        assertEquals(materiaId, salvo.getMateriaId());
    }

    @Test
    void criarEventoSemMateriaContinuaPermitido() throws Exception {
        mockMvc.perform(post("/api/eventos")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Evento sem matéria","data":"2026-12-01","prioridade":false,"materiaId":null}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.materiaId").value(org.hamcrest.Matchers.nullValue()));

        assertNull(eventoRepository.findAll().get(0).getMateriaId());
    }

    @Test
    void rejeitaMateriaDuplicadaIgnorandoMaiusculas() throws Exception {
        mockMvc.perform(post("/api/materias")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Química\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/materias")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\" QUÍMICA \"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void materiaRequerSessaoAutenticada() throws Exception {
        mockMvc.perform(get("/api/materias"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void atividadesESuasAlteracoesSaoIsoladasPorConta() throws Exception {
        String ownerToken = studentToken;
        String otherResponse = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Outra conta","email":"isolamento-%s@ifocus.invalid","senha":"FocusTest2026"}
                                """.formatted(java.util.UUID.randomUUID())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String otherToken = JsonPath.parse(otherResponse).read("$.token", String.class);

        String atividadeResponse = mockMvc.perform(post("/api/atividade/cadastrar")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Revisar capítulo","tipo_de_atividade":"Estudo","prazo":"2026-12-10","disciplina":"Biologia","prioridade":false,"status":"A_FAZER"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        long atividadeId = ((Number) JsonPath.parse(atividadeResponse).read("$.id_atividade")).longValue();

        mockMvc.perform(get("/api/atividade/listar")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id_atividade").value(atividadeId));
        mockMvc.perform(get("/api/atividade/listar")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                        "/api/atividade/{id}/status", atividadeId)
                        .header("Authorization", "Bearer " + otherToken)
                        .param("novoStatus", "FEITA"))
                .andExpect(status().isNotFound());
    }

    @Test
    void materiasEEventosSaoIsoladosPorConta() throws Exception {
        String otherResponse = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Outra conta","email":"dados-%s@ifocus.invalid","senha":"FocusTest2026"}
                                """.formatted(java.util.UUID.randomUUID())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String otherToken = JsonPath.parse(otherResponse).read("$.token", String.class);

        mockMvc.perform(post("/api/materias")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Matemática privada\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/eventos")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Evento privado","data":"2026-12-01","prioridade":false,"materiaId":null}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/materias").header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/eventos").header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
