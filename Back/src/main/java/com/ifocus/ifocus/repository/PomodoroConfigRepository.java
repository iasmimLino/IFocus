package com.ifocus.ifocus.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ifocus.ifocus.models.PomodoroConfig;

public interface PomodoroConfigRepository extends JpaRepository<PomodoroConfig, Long> {

    @Query("SELECT c FROM PomodoroConfig c WHERE c.usuario.id_user = :userId")
    Optional<PomodoroConfig> findByUserId(@Param("userId") Long userId);
}
