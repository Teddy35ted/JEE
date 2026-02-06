# 📋 Récapitulatif du Projet - Système Bancaire EGA

## 🏦 Vue d'ensemble
Application bancaire full-stack avec gestion des comptes, opérations bancaires et administration complète.

---

## 👤 Fonctionnalités Côté Client

### Authentification
- Connexion sécurisée avec JWT
- Changement de mot de passe avec visibilité toggle
- **Code:** [AuthService](FRONTEND/ega_project/src/app/services/auth.service.ts) | [LoginComponent](FRONTEND/ega_project/src/app/auth/login.component.ts)

### Dashboard
- Vue d'ensemble des comptes et soldes
- Statistiques personnelles avec cache management
- **Code:** [DashboardComponent](FRONTEND/ega_project/src/app/dashboard/dashboard.component.ts)

### Gestion des Comptes
- Liste des comptes avec IBAN Togolais (TG53)
- Consultation des détails et historique
- **Code:** [ComptesComponent](FRONTEND/ega_project/src/app/comptes/comptes.component.ts) | [CompteService Backend](BACKEND/ega_project/src/main/java/com/project/ega_project/service/CompteService.java)

### Opérations Bancaires
- Dépôt d'argent
- Retrait d'argent
- Virement entre comptes (internes et externes)
- **Code:** [OperationsComponent](FRONTEND/ega_project/src/app/operations/operations.component.ts)

### Profil Personnel
- Modification des informations personnelles
- Changement de mot de passe sécurisé
- **Code:** [ProfileComponent](FRONTEND/ega_project/src/app/profile/profile.component.ts)

---

## 🔐 Fonctionnalités Côté Admin

### Dashboard Administrateur
- Statistiques globales (clients, comptes, transactions)
- Vue d'ensemble du système avec rafraîchissement automatique
- **Code:** [AdminDashboardComponent](FRONTEND/ega_project/src/app/admin/admin-dashboard.component.ts) | [DashboardController Backend](BACKEND/ega_project/src/main/java/com/project/ega_project/controller/DashboardController.java)

### Gestion des Clients
- Création de nouveaux clients (inscription admin-only)
- Modification des informations clients
- Liste complète avec recherche (500 clients)
- **Code:** [AdminClientsComponent](FRONTEND/ega_project/src/app/admin/admin-clients.component.ts) | [ClientController Backend](BACKEND/ega_project/src/main/java/com/project/ega_project/controller/ClientController.java)

### Gestion des Comptes
- Création de comptes avec génération automatique d'IBAN
- Activation/désactivation des comptes
- Consultation et modification
- **Code:** [AdminComptesComponent](FRONTEND/ega_project/src/app/admin/admin-comptes.component.ts) | [CompteController Backend](BACKEND/ega_project/src/main/java/com/project/ega_project/controller/CompteController.java)

### Gestion des Transactions
- Historique complet de toutes les transactions
- Filtrage et recherche avancée
- **Code:** [AdminTransactionsComponent](FRONTEND/ega_project/src/app/admin/admin-transactions.component.ts)

### Profil Administrateur
- Modification du profil admin
- Changement de mot de passe sécurisé
- **Code:** [AdminProfileComponent](FRONTEND/ega_project/src/app/admin/admin-profile.component.ts)

---

## 🔒 Sécurité & JWT

### Génération et Validation des Tokens
- Token JWT généré à la connexion (validité: 24h)
- Contient: username, roles, expiration
- **Backend:** [JwtUtil](BACKEND/ega_project/src/main/java/com/project/ega_project/security/JwtUtil.java) | [JwtAuthenticationFilter](BACKEND/ega_project/src/main/java/com/project/ega_project/security/JwtAuthenticationFilter.java)

### Intercepteur HTTP
- Ajout automatique du token dans les headers (Authorization: Bearer)
- Gestion des erreurs 401/403
- **Frontend:** [AuthInterceptor](FRONTEND/ega_project/src/app/interceptors/auth.interceptor.ts)

### Protection des Routes
- Guard client: accès aux pages client uniquement si authentifié
- Guard admin: accès admin uniquement pour les utilisateurs avec rôle ADMIN
- **Frontend:** [AuthGuard](FRONTEND/ega_project/src/app/guards/auth.guard.ts) | [AdminGuard](FRONTEND/ega_project/src/app/guards/admin.guard.ts)

### Configuration Sécurité Backend
- Spring Security avec filtres JWT
- CORS configuré pour le frontend
- Endpoints publics: /api/auth/**, /api/public/**
- **Backend:** [SecurityConfig](BACKEND/ega_project/src/main/java/com/project/ega_project/config/SecurityConfig.java)

### Stockage du Token
- LocalStorage côté client
- Suppression automatique à la déconnexion
- **Frontend:** [AuthService](FRONTEND/ega_project/src/app/services/auth.service.ts)

---

## 📊 Base de Données

### Structure
- MySQL avec Flyway pour les migrations
- IBAN au format Togolais: TG53 + 24 chiffres
- **Migrations:** [V3__update_iban_to_togo.sql](BACKEND/ega_project/src/main/resources/db/migration/V3__update_iban_to_togo.sql)

---

**Projet développé avec Spring Boot (Backend) & Angular 18 (Frontend)**
