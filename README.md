# 🏦 Système Bancaire EGA - Guide Complet

## 📖 Qu'est-ce que c'est ?
Une application bancaire complète qui permet aux clients de gérer leurs comptes et à l'administration de superviser toutes les opérations. L'application fonctionne sur deux parties : 
- **Le serveur (Backend)** : gère les données et la logique métier
- **L'interface web (Frontend)** : ce que vous voyez et utilisez dans votre navigateur

---

## 🚀 Comment démarrer l'application

### Étape 1 : Démarrer le serveur (Backend)
Ouvrez un terminal et tapez :
```bash
cd BACKEND\ega_project
mvn clean spring-boot:run
```
Le serveur sera accessible sur : http://localhost:8080

### Étape 2 : Démarrer l'interface web (Frontend)
Ouvrez un autre terminal et tapez :
```bash
cd FRONTEND\ega_project
ng serve
```
L'application sera accessible sur : http://localhost:4200

---

## 👤 Ce que les clients peuvent faire

### Se connecter et gérer leur compte
- **Connexion sécurisée** : Entrez votre nom d'utilisateur et votre mot de passe pour accéder à votre espace
- **Voir/masquer le mot de passe** : Bouton avec icône œil pour afficher ou cacher votre mot de passe
- **Changer de mot de passe** : Possibilité de modifier votre mot de passe à tout moment
- **Fichiers :** [AuthService](FRONTEND/ega_project/src/app/services/auth.service.ts) | [LoginComponent](FRONTEND/ega_project/src/app/auth/login.component.ts)

### Tableau de bord personnel
- **Vue d'ensemble** : Voir rapidement tous vos comptes et leur solde total
- **Statistiques** : Graphiques de vos dépenses et revenus du mois
- **Actualisation rapide** : Les données sont mises en cache pour un affichage instantané
- **Fichier :** [DashboardComponent](FRONTEND/ega_project/src/app/dashboard/dashboard.component.ts)

### Vos comptes bancaires
- **Liste de vos comptes** : Tous vos comptes avec leur numéro IBAN togolais (commence par TG53)
- **Détails de chaque compte** : Type de compte, solde actuel, date d'ouverture
- **Historique complet** : Toutes les opérations effectuées sur chaque compte
- **Fichiers :** [ComptesComponent](FRONTEND/ega_project/src/app/comptes/comptes.component.ts) | [CompteService](BACKEND/ega_project/src/main/java/com/project/ega_project/service/CompteService.java)

### Effectuer des opérations
- **Déposer de l'argent** : Ajouter de l'argent sur votre compte
- **Retirer de l'argent** : Retirer de l'argent de votre compte
- **Faire un virement** : 
  - Vers vos propres comptes (transfert interne)
  - Vers les comptes d'autres personnes (transfert externe)
- **Fichier :** [OperationsComponent](FRONTEND/ega_project/src/app/operations/operations.component.ts)

### Gérer votre profil
- **Modifier vos informations** : Nom, prénom, adresse, téléphone, etc.
- **Changer votre mot de passe** : Avec affichage/masquage pour éviter les erreurs
- **Fichier :** [ProfileComponent](FRONTEND/ega_project/src/app/profile/profile.component.ts)

---

## 🔐 Ce que les administrateurs peuvent faire

### Tableau de bord administrateur
- **Vue globale du système** : 
  - Nombre total de clients inscrits
  - Nombre total de comptes ouverts
  - Nombre de transactions effectuées
- **Actualisation automatique** : Les chiffres se mettent à jour en temps réel
- **Fichiers :** [AdminDashboardComponent](FRONTEND/ega_project/src/app/admin/admin-dashboard.component.ts) | [DashboardController](BACKEND/ega_project/src/main/java/com/project/ega_project/controller/DashboardController.java)

### Gérer les clients
- **Créer de nouveaux clients** : Seul l'admin peut créer des comptes clients (inscription désactivée pour le public)
- **Modifier les informations** : Corriger ou mettre à jour les données des clients
- **Recherche avancée** : Trouver rapidement un client parmi 500+ clients enregistrés
- **Fichiers :** [AdminClientsComponent](FRONTEND/ega_project/src/app/admin/admin-clients.component.ts) | [ClientController](BACKEND/ega_project/src/main/java/com/project/ega_project/controller/ClientController.java)

### Gérer les comptes bancaires
- **Créer de nouveaux comptes** : Le numéro IBAN est généré automatiquement au format togolais
- **Activer ou bloquer un compte** : Contrôle complet sur l'état des comptes
- **Consulter et modifier** : Accès à tous les détails de tous les comptes
- **Fichiers :** [AdminComptesComponent](FRONTEND/ega_project/src/app/admin/admin-comptes.component.ts) | [CompteController](BACKEND/ega_project/src/main/java/com/project/ega_project/controller/CompteController.java)

### Suivre toutes les transactions
- **Historique complet** : Voir toutes les transactions de tous les clients
- **Filtrage avancé** : Rechercher par date, montant, type d'opération, client
- **Fichier :** [AdminTransactionsComponent](FRONTEND/ega_project/src/app/admin/admin-transactions.component.ts)

### Gérer son profil d'administrateur
- **Modifier ses informations** : Nom, prénom, téléphone, adresse
- **Changer son mot de passe** : Avec affichage/masquage sécurisé
- **Fichier :** [AdminProfileComponent](FRONTEND/ega_project/src/app/admin/admin-profile.component.ts)

---

## 🔒 Comment la sécurité fonctionne

### Connexion sécurisée
Quand vous vous connectez, le système crée un **jeton de session** (token) qui prouve votre identité. C'est comme un badge numérique valable 24 heures. Après 24h, vous devez vous reconnecter.

**Comment ça marche :**
1. Vous entrez votre email et mot de passe
2. Le serveur vérifie vos identifiants
3. Si c'est bon, il génère un jeton qui contient : votre nom d'utilisateur, votre rôle (client ou admin), et la date d'expiration
4. Ce jeton est sauvegardé dans votre navigateur

**Fichiers :** [JwtUtil](BACKEND/ega_project/src/main/java/com/project/ega_project/security/JwtUtil.java) | [JwtAuthenticationFilter](BACKEND/ega_project/src/main/java/com/project/ega_project/security/JwtAuthenticationFilter.java)

### Protection automatique
L'application vérifie automatiquement votre jeton à chaque fois que vous faites une action. Vous n'avez rien à faire, c'est transparent pour vous.

**Fichier :** [AuthInterceptor](FRONTEND/ega_project/src/app/interceptors/auth.interceptor.ts)

### Contrôle d'accès
Le système empêche les accès non autorisés :
- **Pour les pages clients** : Vous devez être connecté en tant que client
- **Pour les pages admin** : Vous devez être connecté en tant qu'administrateur

Si vous essayez d'accéder à une page sans permission, vous êtes redirigé vers la page de connexion.

**Fichiers :** [AuthGuard](FRONTEND/ega_project/src/app/guards/auth.guard.ts) | [AdminGuard](FRONTEND/ega_project/src/app/guards/admin.guard.ts)

### Configuration de la sécurité
Le serveur est configuré pour :
- Accepter les connexions depuis l'interface web (CORS activé)
- Permettre l'accès public uniquement aux pages de connexion
- Protéger toutes les autres pages

**Fichier :** [SecurityConfig](BACKEND/ega_project/src/main/java/com/project/ega_project/config/SecurityConfig.java)

### Stockage du jeton
Votre jeton de session est sauvegardé dans votre navigateur (LocalStorage). Quand vous vous déconnectez, il est automatiquement supprimé.

**Fichier :** [AuthService](FRONTEND/ega_project/src/app/services/auth.service.ts)

---

## 📊 La base de données

### Ce qui est stocké
L'application utilise MySQL pour stocker toutes les informations :
- Les clients et leurs informations personnelles
- Les comptes bancaires avec leur solde
- Toutes les transactions effectuées

### Numéros IBAN togolais
Tous les numéros de compte (IBAN) respectent le format togolais : **TG53** suivi de **24 chiffres** (28 caractères au total).

**Exemple :** TG53123456789012345678901234

**Fichier de migration :** [V3__update_iban_to_togo.sql](BACKEND/ega_project/src/main/resources/db/migration/V3__update_iban_to_togo.sql)

---

## 💻 Technologies utilisées

- **Backend (Serveur)** : Spring Boot - Framework Java pour créer le serveur
- **Frontend (Interface)** : Angular 18 - Framework JavaScript pour créer l'interface web
- **Base de données** : MySQL - Stocke toutes les données de l'application

---

**Dernière mise à jour** : 23 janvier 2026
