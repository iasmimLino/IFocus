package com.ifocus.ifocus.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ifocus.ifocus.models.Materia;

public interface MateriaRepository extends JpaRepository<Materia, Long> {

    @Query("SELECT m FROM Materia m WHERE m.usuario.id_user = :userId ORDER BY m.nome ASC")
    List<Materia> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT m FROM Materia m WHERE m.usuario.id_user = :userId AND LOWER(m.nome) = LOWER(:nome)")
    Optional<Materia> findByUserIdAndNomeIgnoreCase(@Param("userId") Long userId, @Param("nome") String nome);

    @Query("SELECT m FROM Materia m WHERE m.id_materia = :id AND m.usuario.id_user = :userId")
    Optional<Materia> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
