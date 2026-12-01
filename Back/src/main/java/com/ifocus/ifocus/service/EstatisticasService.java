package com.ifocus.ifocus.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ifocus.ifocus.models.Atividade;
import com.ifocus.ifocus.models.Atividade_Status;
import com.ifocus.ifocus.models.Materia;
import com.ifocus.ifocus.models.SessaoDeEstudos;
import com.ifocus.ifocus.models.User;
import com.ifocus.ifocus.repository.AtividadeRepository;
import com.ifocus.ifocus.repository.MateriaRepository;
import com.ifocus.ifocus.repository.SessaoDeEstudosRepository;

@Service
public class EstatisticasService {

    private static final String[] CORES = {
        "#2c4a22", "#6f9a5e", "#b07a35", "#567d91", "#a15c53", "#72834a"
    };
    private static final DateTimeFormatter ROTULO_DATA = DateTimeFormatter.ofPattern("dd/M");

    private final MateriaRepository materiaRepository;
    private final AtividadeRepository atividadeRepository;
    private final SessaoDeEstudosRepository sessaoRepository;

    public EstatisticasService(
            MateriaRepository materiaRepository,
            AtividadeRepository atividadeRepository,
            SessaoDeEstudosRepository sessaoRepository) {
        this.materiaRepository = materiaRepository;
        this.atividadeRepository = atividadeRepository;
        this.sessaoRepository = sessaoRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> buscar(User usuario, String periodo) {
        int dias = switch (periodo == null ? "" : periodo) {
            case "1d" -> 1;
            case "1s" -> 7;
            case "2s" -> 14;
            case "3s" -> 21;
            case "1m" -> 30;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período de estatísticas inválido.");
        };

        ZoneId zone = ZoneId.systemDefault();
        LocalDate hoje = LocalDate.now(zone);
        Instant inicio = hoje.minusDays(dias - 1L).atStartOfDay(zone).toInstant();
        Instant fim = hoje.plusDays(1).atStartOfDay(zone).toInstant();
        List<SessaoDeEstudos> sessoes = sessaoRepository
                .findCompletedFocusByUserIdBetween(usuario.getId_user(), inicio, fim);
        List<Atividade> atividades = atividadeRepository.findAllByUserId(usuario.getId_user());
        List<Materia> materias = materiaRepository.findAllByUserId(usuario.getId_user());

        List<String> datas = criarRotulos(dias, hoje);
        List<Map<String, Object>> dadosMaterias = new ArrayList<>();
        for (int indice = 0; indice < materias.size(); indice++) {
            Materia materia = materias.get(indice);
            List<Double> serie = new ArrayList<>(java.util.Collections.nCopies(7, 0.0));
            long totalSegundos = 0;
            for (SessaoDeEstudos sessao : sessoes) {
                if (sessao.getMateria() == null
                        || !materia.getId_materia().equals(sessao.getMateria().getId_materia())
                        || sessao.getDuracaoConcluidaSegundos() == null
                        || sessao.getConcluidaEm() == null) {
                    continue;
                }
                long segundos = sessao.getDuracaoConcluidaSegundos();
                totalSegundos += segundos;
                int bucket = bucket(sessao.getConcluidaEm(), inicio, fim, dias, zone);
                serie.set(bucket, serie.get(bucket) + segundos / 60.0);
            }

            long paraFazer = 0;
            long fazendo = 0;
            long feitas = 0;
            for (Atividade atividade : atividades) {
                if (!materia.getId_materia().equals(atividade.getMateriaId())) {
                    continue;
                }
                Atividade_Status status = atividade.getStatus();
                if (status == Atividade_Status.A_FAZER) paraFazer++;
                else if (status == Atividade_Status.FAZENDO) fazendo++;
                else if (status == Atividade_Status.FEITA) feitas++;
            }

            Map<String, Object> item = new HashMap<>();
            item.put("id", materia.getId_materia());
            item.put("nome", materia.getNome());
            item.put("cor", CORES[indice % CORES.length]);
            item.put("paraFazer", paraFazer);
            item.put("emAndamento", fazendo);
            item.put("feitas", feitas);
            item.put("totalHr", formatarDuracao(totalSegundos));
            item.put("serie", serie);
            dadosMaterias.add(item);
        }

        List<SessaoDeEstudos> semMateria = sessoes.stream()
                .filter(sessao -> sessao.getMateria() == null)
                .filter(sessao -> sessao.getDuracaoConcluidaSegundos() != null)
                .toList();
        if (!semMateria.isEmpty()) {
            List<Double> serie = new ArrayList<>(java.util.Collections.nCopies(7, 0.0));
            long totalSegundos = 0;
            for (SessaoDeEstudos sessao : semMateria) {
                long segundos = sessao.getDuracaoConcluidaSegundos();
                totalSegundos += segundos;
                int bucket = bucket(sessao.getConcluidaEm(), inicio, fim, dias, zone);
                serie.set(bucket, serie.get(bucket) + segundos / 60.0);
            }
            Map<String, Object> item = new HashMap<>();
            item.put("id", "sem-materia");
            item.put("nome", "Sem matéria");
            item.put("cor", CORES[materias.size() % CORES.length]);
            item.put("paraFazer", 0);
            item.put("emAndamento", 0);
            item.put("feitas", 0);
            item.put("totalHr", formatarDuracao(totalSegundos));
            item.put("serie", serie);
            dadosMaterias.add(item);
        }

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("datas", datas);
        resultado.put("materias", dadosMaterias);
        return resultado;
    }

    private List<String> criarRotulos(int dias, LocalDate hoje) {
        List<String> datas = new ArrayList<>(7);
        for (int indice = 0; indice < 7; indice++) {
            if (dias == 1) {
                datas.add(String.format("%02dh", indice * 4));
            } else {
                long diasDesdeInicio = Math.round((dias - 1.0) * indice / 6.0);
                datas.add(hoje.minusDays(dias - 1L - diasDesdeInicio).format(ROTULO_DATA));
            }
        }
        return datas;
    }

    private int bucket(Instant momento, Instant inicio, Instant fim, int dias, ZoneId zone) {
        if (dias == 1) {
            return Math.min(6, momento.atZone(zone).getHour() / 4);
        }
        double progresso = (double) (momento.toEpochMilli() - inicio.toEpochMilli())
                / (fim.toEpochMilli() - inicio.toEpochMilli());
        return Math.max(0, Math.min(6, (int) Math.floor(progresso * 7)));
    }

    private String formatarDuracao(long segundos) {
        long horas = segundos / 3600;
        long minutos = (segundos % 3600) / 60;
        long resto = segundos % 60;
        return String.format("%d:%02d:%02d", horas, minutos, resto);
    }
}
