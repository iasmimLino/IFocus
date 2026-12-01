package com.ifocus.ifocus.service;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.ifocus.ifocus.DTO.PomodoroSessionRequestDTO;
import com.ifocus.ifocus.DTO.SessaoDeEstudosDTO;
import com.ifocus.ifocus.models.Atividade;
import com.ifocus.ifocus.models.SessaoDeEstudos;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.repository.AtividadeRepository;
import com.ifocus.ifocus.repository.SessaoDeEstudosRepository;

@Service
public class SessaoDeEstudosService {

    private final SessaoDeEstudosRepository repositorySessaoDeEstudos;
    private final MateriaService materiaService;
    private final AtividadeRepository atividadeRepository;

    public SessaoDeEstudosService(
            SessaoDeEstudosRepository repositorySessaoDeEstudos,
            MateriaService materiaService,
            AtividadeRepository atividadeRepository) {
        this.repositorySessaoDeEstudos = repositorySessaoDeEstudos;
        this.materiaService = materiaService;
        this.atividadeRepository = atividadeRepository;
    }

    @Transactional(readOnly = true)
    public List<SessaoDeEstudosDTO> Listar(User usuario) {
        return repositorySessaoDeEstudos.findAllByUserId(usuario.getId_user()).stream()
                .map(SessaoDeEstudosDTO::new)
                .toList();
    }

    @Transactional
    public SessaoDeEstudosDTO insert(SessaoDeEstudosDTO dto, User usuario) {
        materiaService.validarPertenceAoUsuario(dto.getIdMateria(), usuario);
        SessaoDeEstudos entidade = new SessaoDeEstudos();
        entidade.setTempo(dto.getTempo() == null ? new Date() : dto.getTempo());
        entidade.setEtapas(dto.getEtapas() == null || dto.getEtapas() <= 0 ? 1 : dto.getEtapas());
        entidade.setUsuario(usuario);
        entidade.setTipo("FOCO");
        entidade.setStatus("CONCLUIDA");
        entidade.setConcluidaEm(entidade.getTempo().toInstant());
        entidade.setIniciadaEm(entidade.getTempo().toInstant());
        if (dto.getIdMateria() != null) {
            entidade.setMateria(materiaService.buscarEntidade(dto.getIdMateria(), usuario));
        }
        return new SessaoDeEstudosDTO(repositorySessaoDeEstudos.saveAndFlush(entidade));
    }

    @Transactional
    public SessaoDeEstudosDTO registrarConclusao(PomodoroSessionRequestDTO request, User usuario) {
        SessaoDeEstudos existente = repositorySessaoDeEstudos
                .findByUserIdAndClientKey(usuario.getId_user(), request.getClientKey())
                .orElse(null);
        if (existente != null) {
            return new SessaoDeEstudosDTO(existente);
        }

        Long planejada = request.getDuracaoPlanejadaSegundos();
        Long concluida = request.getDuracaoConcluidaSegundos();
        if (planejada == null || concluida == null || concluida <= 0 || concluida > planejada) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A duração concluída deve ser positiva e não pode exceder a planejada.");
        }

        materiaService.validarPertenceAoUsuario(request.getMateriaId(), usuario);
        Atividade atividade = null;
        if (request.getAtividadeId() != null) {
            atividade = atividadeRepository.findByIdAndUserId(request.getAtividadeId(), usuario.getId_user())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "A tarefa selecionada não pertence a esta conta."));
        }

        Instant concluidaEm = Instant.now();
        Instant iniciadaEm = request.getIniciadaEm() == null
                ? concluidaEm.minusSeconds(concluida)
                : request.getIniciadaEm();
        if (iniciadaEm.isAfter(concluidaEm)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O início da sessão não pode estar no futuro.");
        }

        SessaoDeEstudos sessao = new SessaoDeEstudos();
        sessao.setUsuario(usuario);
        sessao.setMateria(request.getMateriaId() == null
                ? null
                : materiaService.buscarEntidade(request.getMateriaId(), usuario));
        sessao.setAtividade(atividade);
        sessao.setTipo(request.getTipo());
        sessao.setDuracaoPlanejadaSegundos(planejada);
        sessao.setDuracaoConcluidaSegundos(concluida);
        sessao.setIniciadaEm(iniciadaEm);
        sessao.setConcluidaEm(concluidaEm);
        sessao.setStatus("CONCLUIDA");
        sessao.setClientKey(request.getClientKey());
        sessao.setEtapas(1);
        sessao.setTempo(Date.from(iniciadaEm));
        return new SessaoDeEstudosDTO(repositorySessaoDeEstudos.saveAndFlush(sessao));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> obterProgressoDiario(User usuario) {
        Map<java.time.LocalDate, Long> porData = new TreeMap<>();
        for (SessaoDeEstudos sessao : sessoesConcluidas(usuario, "FOCO")) {
            porData.merge(
                    sessao.getConcluidaEm().atZone(ZoneId.systemDefault()).toLocalDate(), 1L, Long::sum);
        }
        return porData.entrySet().stream().map(entrada -> {
            Map<String, Object> linha = new HashMap<>();
            linha.put("data", entrada.getKey());
            linha.put("totalEtapas", entrada.getValue());
            return linha;
        }).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> obterResumoGeral(User usuario) {
        List<SessaoDeEstudos> concluidas = sessoesConcluidas(usuario, "FOCO");
        Map<String, Object> resumo = new HashMap<>();
        resumo.put("totalSessoes", concluidas.size());
        resumo.put("totalEtapas", concluidas.size());
        resumo.put("totalSegundos", concluidas.stream()
                .mapToLong(sessao -> sessao.getDuracaoConcluidaSegundos() == null
                        ? 0
                        : sessao.getDuracaoConcluidaSegundos())
                .sum());
        return resumo;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> obterTempoPorMateria(User usuario) {
        Map<String, Long> porMateria = new TreeMap<>();
        for (SessaoDeEstudos sessao : sessoesConcluidas(usuario, "FOCO")) {
            if (sessao.getMateria() == null) {
                continue;
            }
            porMateria.merge(sessao.getMateria().getNome(),
                    sessao.getDuracaoConcluidaSegundos() == null ? 0 : sessao.getDuracaoConcluidaSegundos(),
                    Long::sum);
        }
        return porMateria.entrySet().stream().map(entrada -> {
            Map<String, Object> linha = new HashMap<>();
            linha.put("materia", entrada.getKey());
            linha.put("totalSegundos", entrada.getValue());
            return linha;
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<String> sugerirHorariosVagos(User usuario) {
        Map<Integer, Long> porHora = new TreeMap<>();
        for (SessaoDeEstudos sessao : sessoesConcluidas(usuario, "FOCO")) {
            int hora = sessao.getIniciadaEm().atZone(ZoneId.systemDefault()).getHour();
            porHora.merge(hora, 1L, Long::sum);
        }
        return porHora.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .map(entrada -> String.format("%02d:00 - %02d:00", entrada.getKey(), (entrada.getKey() + 1) % 24))
                .toList();
    }

    private List<SessaoDeEstudos> sessoesConcluidas(User usuario, String tipo) {
        return repositorySessaoDeEstudos.findAllByUserId(usuario.getId_user()).stream()
                .filter(sessao -> "CONCLUIDA".equals(sessao.getStatus()))
                .filter(sessao -> tipo.equals(sessao.getTipo()))
                .filter(sessao -> sessao.getConcluidaEm() != null)
                .toList();
    }
}


