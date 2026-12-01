package com.ifocus.ifocus.controller;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.models.PasswordResetToken;
import com.ifocus.ifocus.repository.UserRepository;
import com.ifocus.ifocus.repository.PasswordResetTokenRepository;
import com.ifocus.ifocus.repository.AtividadeRepository;
import com.ifocus.ifocus.repository.EventoRepository;
import com.ifocus.ifocus.repository.MateriaRepository;
import com.ifocus.ifocus.repository.PomodoroConfigRepository;
import com.ifocus.ifocus.repository.SessaoDeEstudosRepository;
import com.ifocus.ifocus.repository.NotificationPreferencesRepository;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.Duration;
import java.util.HexFormat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class UserAuthIntegrationTest {

    private static final String EMAIL = "persistencia-teste@ifocus.invalid";
    private static final String PASSWORD = "FocusTest2026";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private AtividadeRepository atividadeRepository;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private MateriaRepository materiaRepository;

    @Autowired
    private PomodoroConfigRepository pomodoroConfigRepository;

    @Autowired
    private SessaoDeEstudosRepository sessaoDeEstudosRepository;

    @Autowired
    private NotificationPreferencesRepository notificationPreferencesRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void clearUsers() {
        passwordResetTokenRepository.deleteAll();
        sessaoDeEstudosRepository.deleteAll();
        eventoRepository.deleteAll();
        atividadeRepository.deleteAll();
        materiaRepository.deleteAll();
        pomodoroConfigRepository.deleteAll();
        notificationPreferencesRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registrationStoresBCryptPasswordAndLoginValidatesIt() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Conta de teste","email":"persistencia-teste@ifocus.invalid","senha":"FocusTest2026"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value(EMAIL))
                .andExpect(jsonPath("$.user.senha").doesNotExist());

        User saved = userRepository.findByEmailIgnoreCase(EMAIL).orElseThrow();
        assertNotEquals(PASSWORD, saved.getSenha());
        assertTrue(passwordEncoder.matches(PASSWORD, saved.getSenha()));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"emailOuCpf":"persistencia-teste@ifocus.invalid","senha":"FocusTest2026"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.senha").doesNotExist());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"emailOuCpf":"persistencia-teste@ifocus.invalid","senha":"WrongPass2026"}
                                """))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"emailOuCpf":"inexistente@ifocus.invalid","senha":"FocusTest2026"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registrationRejectsDuplicateEmailRegardlessOfCase() throws Exception {
        String body = """
                {"nomeCompleto":"Conta de teste","email":"persistencia-teste@ifocus.invalid","senha":"FocusTest2026"}
                """;
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Outra conta","email":"PERSISTENCIA-TESTE@ifocus.invalid","senha":"FocusTest2026"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void passwordChangeIsVerifiedAndPersistedByBackend() throws Exception {
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Troca de senha","email":"troca-senha@ifocus.invalid","senha":"FocusTest2026"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.parse(response).read("$.token", String.class);

        mockMvc.perform(post("/api/auth/password/change")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\":\"WrongPass2026\",\"novaSenha\":\"NewFocus2026\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/auth/password/change")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\":\"FocusTest2026\",\"novaSenha\":\"NewFocus2026\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"emailOuCpf":"troca-senha@ifocus.invalid","senha":"NewFocus2026"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"emailOuCpf":"troca-senha@ifocus.invalid","senha":"FocusTest2026"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedSessionCanBeValidatedAndRevoked() throws Exception {
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Sessão de teste","email":"sessao-teste@ifocus.invalid","senha":"FocusTest2026"}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String token = JsonPath.parse(response).read("$.token", String.class);

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/eventos"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/usuario/listar").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void passwordRecoveryFailsClosedWhenEmailIsNotConfigured() throws Exception {
        mockMvc.perform(post("/api/auth/password-reset/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nao-existe@ifocus.invalid\"}"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void resetTokenChangesPasswordAndCanOnlyBeUsedOnce() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomeCompleto":"Redefinição de teste","email":"redefinir-teste@ifocus.invalid","senha":"FocusTest2026"}
                                """))
                .andExpect(status().isCreated());

        User user = userRepository.findByEmailIgnoreCase("redefinir-teste@ifocus.invalid").orElseThrow();
        String rawToken = "one-time-reset-token";
        String tokenHash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        passwordResetTokenRepository.saveAndFlush(
                new PasswordResetToken(tokenHash, user, Instant.now().plus(Duration.ofMinutes(15))));

        mockMvc.perform(post("/api/auth/password-reset/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"one-time-reset-token","senha":"NewFocus2026"}
                                """))
                .andExpect(status().isNoContent());

        User updated = userRepository.findByEmailIgnoreCase("redefinir-teste@ifocus.invalid").orElseThrow();
        assertTrue(passwordEncoder.matches("NewFocus2026", updated.getSenha()));
        assertNotEquals("NewFocus2026", updated.getSenha());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"emailOuCpf":"redefinir-teste@ifocus.invalid","senha":"NewFocus2026"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"emailOuCpf":"redefinir-teste@ifocus.invalid","senha":"FocusTest2026"}
                                """))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/password-reset/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"one-time-reset-token","senha":"OtherFocus2026"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
