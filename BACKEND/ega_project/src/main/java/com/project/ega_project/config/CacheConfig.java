package com.project.ega_project.config;

import java.util.concurrent.TimeUnit;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.github.benmanes.caffeine.cache.Caffeine;

/**
 * Configuration optimisée du cache avec Caffeine pour améliorer les performances
 * Le cache réduit la latence en stockant en mémoire les données fréquemment accédées
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Configuration du gestionnaire de cache avec Caffeine
     * Caffeine est plus performant que le cache par défaut de Spring
     */
    @Bean
    @Primary
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
            "adminClients",           // Cache pour la liste des clients admin
            "clientActivities",       // Cache pour les activités des clients
            "adminStatistics",        // Cache pour les statistiques admin
            "adminTransactions",      // Cache pour toutes les transactions admin
            "allComptes",            // Cache pour tous les comptes
            "clientDetails"          // Cache pour les détails d'un client
        );
        
        cacheManager.setCaffeine(Caffeine.newBuilder()
            // Taille maximale du cache
            .maximumSize(1000)
            // Expire après 5 minutes sans accès
            .expireAfterWrite(5, TimeUnit.MINUTES)
            // Expire après 10 minutes depuis la dernière écriture
            .expireAfterAccess(10, TimeUnit.MINUTES)
            // Statistiques pour monitoring
            .recordStats()
        );
        
        return cacheManager;
    }
    
    /**
     * Cache spécifique pour les données qui changent rarement
     * (ex: statistiques globales)
     */
    @Bean
    public CacheManager longTermCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .maximumSize(100)
            .expireAfterWrite(15, TimeUnit.MINUTES)
            .recordStats()
        );
        
        return cacheManager;
    }
}
