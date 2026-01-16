-- Script de nettoyage pour tests - Supprime tous les clients sauf l'admin
-- À exécuter dans MySQL Workbench ou en ligne de commande

USE ega_backing;

-- 1. Afficher les comptes admin avant suppression
SELECT u.id, u.username, u.role, c.nom, c.prenom, c.email 
FROM utilisateurs u 
LEFT JOIN clients c ON u.client_id = c.id 
WHERE u.role = 'ROLE_ADMIN';

-- 2. Supprimer toutes les transactions (pour éviter les contraintes FK)
DELETE FROM transactions 
WHERE compte_source_numero_compte IN (
    SELECT numero_compte FROM comptes WHERE proprietaire_id IN (
        SELECT c.id FROM clients c 
        LEFT JOIN utilisateurs u ON c.id = u.client_id 
        WHERE u.role IS NULL OR u.role != 'ROLE_ADMIN'
    )
)
OR compte_destination_numero_compte IN (
    SELECT numero_compte FROM comptes WHERE proprietaire_id IN (
        SELECT c.id FROM clients c 
        LEFT JOIN utilisateurs u ON c.id = u.client_id 
        WHERE u.role IS NULL OR u.role != 'ROLE_ADMIN'
    )
);

-- 3. Supprimer tous les comptes des non-admin
DELETE FROM comptes 
WHERE proprietaire_id IN (
    SELECT c.id FROM clients c 
    LEFT JOIN utilisateurs u ON c.id = u.client_id 
    WHERE u.role IS NULL OR u.role != 'ROLE_ADMIN'
);

-- 4. Supprimer les utilisateurs non-admin
DELETE FROM utilisateurs 
WHERE role IS NULL OR role != 'ROLE_ADMIN';

-- 5. Supprimer les clients sans utilisateur (non-admin)
DELETE FROM clients 
WHERE id NOT IN (
    SELECT DISTINCT client_id FROM utilisateurs WHERE role = 'ROLE_ADMIN'
);

-- 6. Vérifier le résultat
SELECT 'Utilisateurs restants:' as info;
SELECT u.id, u.username, u.role, c.nom, c.prenom, c.email, c.actif
FROM utilisateurs u 
LEFT JOIN clients c ON u.client_id = c.id;

SELECT 'Nombre total de clients:' as info, COUNT(*) as total FROM clients;
SELECT 'Nombre total de comptes:' as info, COUNT(*) as total FROM comptes;
SELECT 'Nombre total de transactions:' as info, COUNT(*) as total FROM transactions;

-- 7. Réinitialiser les auto_increment pour repartir de 1
ALTER TABLE clients AUTO_INCREMENT = 100;
ALTER TABLE comptes AUTO_INCREMENT = 100;
ALTER TABLE transactions AUTO_INCREMENT = 100;
