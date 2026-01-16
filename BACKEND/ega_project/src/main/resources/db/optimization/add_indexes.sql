-- Optimisations des performances pour l'interface administrateur
-- Ces index améliorent les requêtes de recherche et de filtrage

-- Index sur la table clients (déjà définis dans l'entité, à vérifier)
CREATE INDEX IF NOT EXISTS idx_client_email ON clients(email);
CREATE INDEX IF NOT EXISTS idx_client_nom ON clients(nom);
CREATE INDEX IF NOT EXISTS idx_client_prenom ON clients(prenom);
CREATE INDEX IF NOT EXISTS idx_client_telephone ON clients(telephone);
CREATE INDEX IF NOT EXISTS idx_client_actif ON clients(actif);

-- Index sur la table comptes
CREATE INDEX IF NOT EXISTS idx_compte_proprietaire ON comptes(client_id);
CREATE INDEX IF NOT EXISTS idx_compte_actif ON comptes(actif);
CREATE INDEX IF NOT EXISTS idx_compte_numero ON comptes(numero_compte);

-- Index sur la table transactions pour les requêtes d'historique
CREATE INDEX IF NOT EXISTS idx_transaction_source ON transactions(compte_source_id);
CREATE INDEX IF NOT EXISTS idx_transaction_destination ON transactions(compte_destination_id);
CREATE INDEX IF NOT EXISTS idx_transaction_date ON transactions(date_operation DESC);

-- Index composé pour les recherches fréquentes
CREATE INDEX IF NOT EXISTS idx_client_nom_prenom ON clients(nom, prenom);
CREATE INDEX IF NOT EXISTS idx_compte_proprietaire_actif ON comptes(client_id, actif);

-- Analyser les tables pour mettre à jour les statistiques MySQL
ANALYZE TABLE clients;
ANALYZE TABLE comptes;
ANALYZE TABLE transactions;
ANALYZE TABLE utilisateurs;
