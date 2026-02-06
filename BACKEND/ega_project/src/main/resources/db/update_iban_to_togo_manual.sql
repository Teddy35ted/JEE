-- Script manuel pour mettre à jour les IBAN existants vers le format togolais (TG)
-- À exécuter manuellement si Flyway n'est pas configuré
-- Ce script remplace tous les IBAN existants par des IBAN au format togolais

USE ega_backing;

-- Afficher les IBAN actuels avant modification
SELECT 
    id, 
    numero_compte AS iban_actuel,
    type_compte,
    actif
FROM comptes
ORDER BY id;

-- Mise à jour des IBAN pour utiliser le code pays Togo (TG53 + 24 chiffres)
-- Note: MySQL génère des numéros aléatoires pour chaque ligne

-- Compte 1
UPDATE comptes 
SET numero_compte = CONCAT('TG53', LPAD(FLOOR(RAND() * 1000000000000), 12, '0'), LPAD(FLOOR(RAND() * 1000000000000), 12, '0'))
WHERE id = 1;

-- Compte 2 (si existe)
UPDATE comptes 
SET numero_compte = CONCAT('TG53', LPAD(FLOOR(RAND() * 1000000000000), 12, '0'), LPAD(FLOOR(RAND() * 1000000000000), 12, '0'))
WHERE id = 2;

-- Compte 3 (si existe)
UPDATE comptes 
SET numero_compte = CONCAT('TG53', LPAD(FLOOR(RAND() * 1000000000000), 12, '0'), LPAD(FLOOR(RAND() * 1000000000000), 12, '0'))
WHERE id = 3;

-- Pour tous les autres comptes
UPDATE comptes 
SET numero_compte = CONCAT('TG53', LPAD(FLOOR(RAND() * 1000000000000), 12, '0'), LPAD(FLOOR(RAND() * 1000000000000), 12, '0'))
WHERE id > 3 
  AND (numero_compte NOT LIKE 'TG%' OR LENGTH(numero_compte) != 28);

-- Vérification après modification
SELECT 
    id,
    numero_compte AS nouvel_iban,
    type_compte,
    actif,
    CASE 
        WHEN numero_compte LIKE 'TG53%' AND LENGTH(numero_compte) = 28 THEN '✓ Valide'
        ELSE '✗ Invalide'
    END AS format_valide
FROM comptes
ORDER BY id;

-- Statistiques
SELECT 
    COUNT(*) as total_comptes,
    SUM(CASE WHEN numero_compte LIKE 'TG53%' AND LENGTH(numero_compte) = 28 THEN 1 ELSE 0 END) as comptes_togo_valides,
    SUM(CASE WHEN numero_compte NOT LIKE 'TG53%' OR LENGTH(numero_compte) != 28 THEN 1 ELSE 0 END) as comptes_invalides
FROM comptes;
