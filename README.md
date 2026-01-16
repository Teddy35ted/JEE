# 🏦 Projet EGA Banking - Système de Gestion Bancaire

Application bancaire complète développée avec Spring Boot (Backend) et Angular (Frontend).

---

## 📋 Structure du Projet

```
PROJET JEE/
├── BACKEND/
│   └── ega_project/          # API Spring Boot
│       ├── clean-database.ps1       # Script PowerShell de nettoyage
│       ├── clean-database.bat       # Script Batch de nettoyage
│       ├── GUIDE_NETTOYAGE_BDD.md  # Documentation nettoyage
│       └── README.md                # Documentation backend
│
├── FRONTEND/
│   └── ega_project/          # Application Angular
│       └── README.md                # Documentation frontend
│
├── demarrer.bat              # Script de démarrage rapide
└── MODIFICATIONS_20260112.md # Dernières modifications
```

---

## 🚀 Démarrage Rapide

### Option 1 : Script Automatisé (Windows)

```cmd
demarrer.bat all
```

Cela va :
1. Nettoyer la base de données
2. Vérifier la configuration
3. Compiler le projet
4. Démarrer le backend

### Option 2 : Manuel

**Backend** :
```bash
cd BACKEND\ega_project
mvn clean spring-boot:run
```

**Frontend** :
```bash
cd FRONTEND\ega_project
ng serve
```

---

## 📝 Dernières Modifications (12 janvier 2026)

### ✅ 1. Statut Actif par Défaut
Les clients sont maintenant **actifs par défaut** lors de la création de leur compte.

### ✅ 2. Durée du Token JWT : 24 heures
La durée de validité des tokens a été réduite de **7 jours à 24 heures** pour améliorer la sécurité.

### ✅ 3. Scripts de Nettoyage BDD
Deux scripts facilitent le nettoyage de la base de données :
- `BACKEND/ega_project/clean-database.ps1` (PowerShell)
- `BACKEND/ega_project/clean-database.bat` (Batch)

📖 **Détails complets** : [`MODIFICATIONS_20260112.md`](MODIFICATIONS_20260112.md)

---

## 🗑️ Nettoyage de la Base de Données

Pour supprimer tous les clients de test et ne garder que l'admin :

**PowerShell** :
```powershell
cd BACKEND\ega_project
.\clean-database.ps1
```

**Batch** :
```cmd
cd BACKEND\ega_project
clean-database.bat
```

📖 **Guide complet** : [`BACKEND/ega_project/GUIDE_NETTOYAGE_BDD.md`](BACKEND/ega_project/GUIDE_NETTOYAGE_BDD.md)

---

## 🔐 Authentification et Sécurité

- **JWT** : Tokens valides pendant 24 heures
- **Rôles** : `ROLE_CLIENT`, `ROLE_ADMIN`
- **Email admin** : `tedkouevi601@gmail.com` (protégé)
- **Statut client** : Actif par défaut, modifiable par l'admin
- **Vérification** : Statut vérifié à chaque requête

---

## 📚 Documentation

### Fichiers Principaux
- [`MODIFICATIONS_20260112.md`](MODIFICATIONS_20260112.md) - Vue d'ensemble des dernières modifications
- [`BACKEND/ega_project/README.md`](BACKEND/ega_project/README.md) - Documentation backend
- [`FRONTEND/ega_project/README.md`](FRONTEND/ega_project/README.md) - Documentation frontend

### Guides Spécifiques
- [`BACKEND/ega_project/GUIDE_NETTOYAGE_BDD.md`](BACKEND/ega_project/GUIDE_NETTOYAGE_BDD.md) - Nettoyage de la base
- [`BACKEND/ega_project/RECAPITULATIF_MODIFICATIONS_AUTH.md`](BACKEND/ega_project/RECAPITULATIF_MODIFICATIONS_AUTH.md) - Modifications auth
- [`BACKEND/ega_project/TESTS_RAPIDES_MODIFICATIONS.md`](BACKEND/ega_project/TESTS_RAPIDES_MODIFICATIONS.md) - Tests de vérification

### Documentation Projet
- [`RECAPITULATIF_SECURITE_CLIENTS.md`](RECAPITULATIF_SECURITE_CLIENTS.md) - Sécurité complète
- [`GUIDE_TESTS_SECURITE_CLIENTS.md`](GUIDE_TESTS_SECURITE_CLIENTS.md) - Tests de sécurité
- [`REVUE_LOGIQUE_METIER.md`](REVUE_LOGIQUE_METIER.md) - Logique métier
- [`INTERFACE_ADMIN.md`](INTERFACE_ADMIN.md) - Interface d'administration

---

## 🛠️ Prérequis

### Backend
- JDK 21
- Maven 3.9+
- MySQL 8.x

### Frontend
- Node.js 18+
- Angular CLI 19

---

## 🧪 Tests

### Tests Backend
```bash
cd BACKEND\ega_project
mvn test
```

### Tests Frontend
```bash
cd FRONTEND\ega_project
ng test
```

### Tests Manuels
Consulter [`TESTS_MANUELS_PAS_A_PAS.md`](TESTS_MANUELS_PAS_A_PAS.md)

---

## 🌐 URLs

- **Backend** : http://localhost:8080
- **Frontend** : http://localhost:4200
- **Admin** : http://localhost:4200/admin

---

## 📊 Base de Données

**Configuration** :
- Host : `localhost`
- Port : `3306`
- Database : `ega_backing`
- User : `root`

**Script de nettoyage** : Voir section [Nettoyage de la Base de Données](#-nettoyage-de-la-base-de-données)

---

## 🔧 Configuration

### Backend
Modifier [`BACKEND/ega_project/src/main/resources/application.properties`](BACKEND/ega_project/src/main/resources/application.properties)

### Frontend
Modifier [`FRONTEND/ega_project/src/environments/environment.ts`](FRONTEND/ega_project/src/environments/)

---

## 📞 Support et Dépannage

### Logs Backend
```bash
cd BACKEND\ega_project
tail -f logs/spring.log
```

### Diagnostics
- [`DEBUG_PROFIL.md`](DEBUG_PROFIL.md) - Debug du profil utilisateur
- [`DIAGNOSTIC_PROFIL.md`](DIAGNOSTIC_PROFIL.md) - Diagnostic complet

---

## 🎯 Fonctionnalités Principales

### Pour les Clients
- ✅ Inscription / Connexion
- ✅ Gestion du profil
- ✅ Consultation des comptes
- ✅ Opérations (dépôt, retrait, virement)
- ✅ Historique des transactions
- ✅ Téléchargement de relevés PDF

### Pour l'Admin
- ✅ Vue d'ensemble des clients
- ✅ Activation/Désactivation des clients
- ✅ Gestion des comptes
- ✅ Statistiques en temps réel
- ✅ Recherche et filtrage avancés

---

## 🏗️ Architecture

```
Frontend (Angular) → HTTP → Backend (Spring Boot) → MySQL
                              ↓
                           JWT Auth
```

---

## 📝 Changelog

### 12 janvier 2026
- ✅ Réduction durée token JWT : 7j → 24h
- ✅ Confirmation statut actif par défaut
- ✅ Création scripts de nettoyage BDD
- ✅ Documentation complète

Voir [`MODIFICATIONS_20260112.md`](MODIFICATIONS_20260112.md) pour les détails.

---

## 📄 Licence

Projet académique - JEE

---

**Dernière mise à jour** : 12 janvier 2026
