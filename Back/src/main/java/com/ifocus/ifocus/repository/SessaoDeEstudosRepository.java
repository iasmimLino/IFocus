package com.ifocus.ifocus.repository;

import java.util.List;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.ifocus.ifocus.models.SessaoDeEstudos;

@Repository
public interface SessaoDeEstudosRepository extends JpaRepository<SessaoDeEstudos, Long>{
    @Query("SELECT s FROM SessaoDeEstudos s WHERE s.usuario.id_user = :userId ORDER BY s.tempo DESC")
    List<SessaoDeEstudos> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT s FROM SessaoDeEstudos s WHERE s.usuario.id_user = :userId AND s.clientKey = :clientKey")
    java.util.Optional<SessaoDeEstudos> findByUserIdAndClientKey(
            @Param("userId") Long userId,
            @Param("clientKey") String clientKey);

    @Query("SELECT s FROM SessaoDeEstudos s WHERE s.usuario.id_user = :userId " +
           "AND s.status = 'CONCLUIDA' AND s.tipo = 'FOCO' " +
           "AND s.concluidaEm >= :inicio AND s.concluidaEm < :fim")
    List<SessaoDeEstudos> findCompletedFocusByUserIdBetween(
            @Param("userId") Long userId,
            @Param("inicio") java.time.Instant inicio,
            @Param("fim") java.time.Instant fim);
}