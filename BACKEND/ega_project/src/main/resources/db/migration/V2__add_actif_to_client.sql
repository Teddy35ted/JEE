-- Migration pour ajouter le champ actif à la table Client

ALTER TABLE client 
ADD COLUMN actif BOOLEAN NOT NULL DEFAULT TRUE;

-- Activer tous les clients existants par défaut
UPDATE client SET actif = TRUE WHERE actif IS NULL;

-- Index pour optimiser les requêtes de filtrage
CREATE INDEX idx_client_actif ON client(actif);

-- Commentaire sur la colonne
ALTER TABLE client 
MODIFY COLUMN actif BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Indique si le client est actif (TRUE) ou désactivé (FALSE)';
