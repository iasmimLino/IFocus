package com.ifocus.ifocus.repository;

import com.ifocus.ifocus.models.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.Date;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    @Query("SELECT e FROM Evento e WHERE e.usuario.id_user = :userId ORDER BY e.data ASC")
    List<Evento> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT e FROM Evento e WHERE e.id_evento = :id AND e.usuario.id_user = :userId")
    Optional<Evento> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Query("SELECT e FROM Evento e WHERE e.turma.id_turma = :turmaId AND e.data >= :inicio AND e.data < :fim ORDER BY e.data ASC")
    List<Evento> findByTurmaIdAndDataRange(
            @Param("turmaId") Long turmaId,
            @Param("inicio") Date inicio,
            @Param("fim") Date fim);

    @Query("SELECT e FROM Evento e WHERE e.usuario.id_user = :idUser OR e.turma.id_turma = (SELECT u.turma.id_turma FROM User u WHERE u.id_user = :idUser)")
    List<Evento> findEventosSincronizadosDoUsuario(@Param("idUser") Long idUser);
}
