-- Migration V3: Mise à jour des IBAN pour utiliser le code pays Togo (TG)
-- Remplace tous les IBAN commençant par FR ou NL par des IBAN togolais (TG)

-- Cette migration génère de nouveaux IBAN au format togolais pour tous les comptes existants
-- Format: TG53 + 24 chiffres aléatoires (28 caractères au total)

-- Mise à jour des comptes existants avec des IBAN togolais
UPDATE comptes 
SET numero_compte = CONCAT('TG53', 
    LPAD(FLOOR(RAND() * 1000000000000), 12, '0'),
    LPAD(FLOOR(RAND() * 1000000000000), 12, '0')
)
WHERE numero_compte LIKE 'FR%' 
   OR numero_compte LIKE 'NL%'
   OR LENGTH(numero_compte) != 28
   OR numero_compte NOT LIKE 'TG%';

-- Vérification: afficher le nombre de comptes mis à jour
SELECT 
    COUNT(*) as total_comptes,
    SUM(CASE WHEN numero_compte LIKE 'TG%' THEN 1 ELSE 0 END) as comptes_togo
FROM comptes;
