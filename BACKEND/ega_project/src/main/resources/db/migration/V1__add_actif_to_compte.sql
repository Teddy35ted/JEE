-- Migration pour ajouter la colonne actif aux comptes existants
-- Cette migration sera nécessaire si vous utilisez Flyway/Liquibase

-- Ajouter la colonne actif avec une valeur par défaut TRUE
ALTER TABLE comptes ADD COLUMN IF NOT EXISTS actif BOOLEAN NOT NULL DEFAULT TRUE;

-- Mettre à jour les comptes existants pour être actifs par défaut
UPDATE comptes SET actif = TRUE WHERE actif IS NULL;
