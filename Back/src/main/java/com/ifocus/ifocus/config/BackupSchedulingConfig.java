package com.ifocus.ifocus.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Liga o agendador apenas quando o backup esta habilitado (ifocus.backup.enabled=true). */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "ifocus.backup.enabled", havingValue = "true")
public class BackupSchedulingConfig {
}
