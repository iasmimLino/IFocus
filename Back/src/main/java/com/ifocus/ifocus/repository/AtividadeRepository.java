package com.ifocus.ifocus.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ifocus.ifocus.DTO.AtividadeStatusDTO;
import com.ifocus.ifocus.models.Atividade;

@Repository
public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    @Query("SELECT DISTINCT a FROM Atividade a JOIN a.usuarios u WHERE u.id_user = :userId")
    List<Atividade> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT a FROM Atividade a JOIN a.usuarios u WHERE a.id_atividade = :id AND u.id_user = :userId")
    java.util.Optional<Atividade> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Query("SELECT new com.ifocus.ifocus.DTO.AtividadeStatusDTO(a.status, COUNT(DISTINCT a)) " +
           "FROM Atividade a JOIN a.usuarios u WHERE u.id_user = :userId GROUP BY a.status")
    List<AtividadeStatusDTO> contarAtividadesGroupByStatus(@Param("userId") Long userId);

    List<Atividade> findByPrazo(LocalDate data);

    // Buscar atividades entre duas datas (útil para o alerta de tarefas pendentes)
    List<Atividade> findByPrazoBetween(LocalDate inicio, LocalDate fim);
}