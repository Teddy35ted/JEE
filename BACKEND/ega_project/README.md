# Système de Gestion Bancaire Ega — Backend

Stack: Spring Boot 4.0.1 (Java 21), MySQL 8, JWT Security, JPA, Bean Validation, iban4j, iTextPDF.

## Prérequis
- JDK 21 (OpenJDK ou Oracle)
- Maven 3.9+
- MySQL 8.x (base par défaut: `demo`)

## Configuration
Modifier `src/main/resources/application.properties` si besoin:
- `spring.datasource.*` pour votre instance MySQL
- `app.jwt.secret` (Base64)
- `app.jwt.expiration-ms` → **24h par défaut** (86400000 ms)

## 🗑️ Nettoyage de la Base de Données

Pour nettoyer les données de test et ne garder que l'admin :

**PowerShell (Recommandé)** :
```powershell
.\clean-database.ps1
```

**Batch (Alternative)** :
```cmd
clean-database.bat
```

📖 Voir [`GUIDE_NETTOYAGE_BDD.md`](GUIDE_NETTOYAGE_BDD.md) pour plus de détails.

## Démarrer l'application
```bash
mvn clean spring-boot:run
```
Par défaut l'API écoute sur `http://localhost:8080`.

## Endpoints principaux
- Authentification:
  - POST `/api/auth/register` → retourne JWT
  - POST `/api/auth/login` → retourne JWT
  - POST `/api/auth/refresh` → retourne JWT
- Clients:
  - GET `/api/clients` (ADMIN)
  - GET `/api/clients/{id}`
  - GET `/api/clients/me`
  - POST `/api/clients` (ADMIN)
  - PUT `/api/clients/{id}`
  - DELETE `/api/clients/{id}` (ADMIN)
- Comptes:
  - GET `/api/comptes`
  - GET `/api/comptes/{numeroIban}`
  - POST `/api/comptes` (ADMIN)
  - GET `/api/comptes/client/{clientId}`
  - GET `/api/comptes/me`
  - DELETE `/api/comptes/{numeroIban}` (ADMIN)
- Opérations:
  - POST `/api/operations/depot`
  - POST `/api/operations/retrait`
  - POST `/api/operations/virement`
  - GET `/api/operations/compte/{numeroIban}`
- Relevés:
  - GET `/api/releves/{numeroIban}/periode?start=YYYY-MM-DDTHH:mm:ss&end=YYYY-MM-DDTHH:mm:ss`
  - GET `/api/releves/{numeroIban}/pdf?start=YYYY-MM-DDTHH:mm:ss&end=YYYY-MM-DDTHH:mm:ss`

## Sécurité
- JWT HS256, validity **24h**, roles: `ROLE_CLIENT`, `ROLE_ADMIN`
- CORS activé pour `http://localhost:4200`
- Clients actifs par défaut (`actif = true`)
- Vérification du statut à chaque requête

## 📚 Documentation Complémentaire

- [`GUIDE_NETTOYAGE_BDD.md`](GUIDE_NETTOYAGE_BDD.md) - Guide du script de nettoyage de base de données
- [`RECAPITULATIF_MODIFICATIONS_AUTH.md`](RECAPITULATIF_MODIFICATIONS_AUTH.md) - Modifications authentification et sécurité
- Fichiers projet : `CORRECTIONS_*.md`, `GUIDE_TESTS_*.md`, `RECAPITULATIF_*.md` (dans le dossier racine)

## Notes
- IBAN généré automatiquement au format togolais: TG53 + 24 chiffres (28 caractères)
- PDF généré via iText 5 (relevé période).
- Solde initial à 0.0 lors de la création du compte.

## Postman
Une collection Postman peut être ajoutée ultérieurement; utilisez le JWT (`Authorization: Bearer <token>`) pour tester les endpoints sécurisés.
