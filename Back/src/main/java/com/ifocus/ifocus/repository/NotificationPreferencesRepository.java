package com.ifocus.ifocus.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ifocus.ifocus.models.NotificationPreferences;

public interface NotificationPreferencesRepository extends JpaRepository<NotificationPreferences, Long> {

    @Query("SELECT p FROM NotificationPreferences p WHERE p.usuario.id_user = :userId")
    Optional<NotificationPreferences> findByUserId(@Param("userId") Long userId);
}
