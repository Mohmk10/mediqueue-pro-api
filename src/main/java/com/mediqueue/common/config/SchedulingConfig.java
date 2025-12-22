package com.mediqueue.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Configuration pour activer les tâches planifiées (schedulers).
 *
 * Les jobs planifiés dans l'application:
 * - ReminderService: Envoi des rappels programmés
 * - WaitlistService: Expiration des notifications waitlist
 * - AnalyticsService: Génération des statistiques quotidiennes
 * - NoShowPredictorService: Mise à jour des prédictions no-show
 * - RefreshTokenService: Nettoyage des tokens expirés
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
    // Configuration minimale - @EnableScheduling active les @Scheduled
}
