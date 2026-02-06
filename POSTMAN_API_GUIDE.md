# Guide Postman - API EGA Bank

## 📋 Table des matières
1. [Configuration](#configuration)
2. [Authentification](#authentification)
3. [API Client](#api-client)
4. [API Admin](#api-admin)
5. [Variables d'environnement](#variables-denvironnement)

---

## 🔧 Configuration

### Base URL
```
http://localhost:8080
```

### Headers communs
```
Content-Type: application/json
Accept: application/json
```

### Headers avec authentification
```
Content-Type: application/json
Accept: application/json
Authorization: Bearer {{token}}
```

---

## 🔐 Authentification

### 1. Connexion

**POST** `http://localhost:8080/api/auth/login`

**Body (Client):**
```json
{
  "username": "johndoe",
  "password": "password123"
}
```

**Connexion Admin (Comptes créés automatiquement au démarrage):**

Option 1 - Admin système:
```json
{
  "username": "admin",
  "password": "admin123"
}
```

Option 2 - Admin Ted KOUEVI:
```json
{
  "username": "Prime",
  "password": "feiderusprime"
}
```

**Réponse:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "id": 2,
  "username": "admin",
  "email": "admin@ega.com",
  "role": "ROLE_ADMIN"
}
```

💡 **Note:** 
- Les comptes admin sont créés automatiquement au premier démarrage de l'application
- L'inscription des clients est désormais réservée à l'administrateur
- Les nouveaux clients doivent contacter l'administrateur pour obtenir leurs identifiants

---

### 2. Rafraîchir le token

**POST** `http://localhost:8080/api/auth/refresh`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Réponse:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "id": 1,
  "username": "johndoe",
  "email": "john.doe@example.com",
  "role": "ROLE_CLIENT"
}
```

---

### 3. Changer le mot de passe

**POST** `http://localhost:8080/api/auth/change-password`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Body:**
```json
{
  "currentPassword": "password123",
  "newPassword": "newPassword456",
  "confirmPassword": "newPassword456"
}
```

**Réponse:**
```
Mot de passe changé avec succès
```

---

### 4. Réinitialisation simple du mot de passe

**POST** `http://localhost:8080/api/auth/simple-reset-password`

**Body:**
```json
{
  "email": "john.doe@example.com",
  "newPassword": "newPassword789",
  "confirmPassword": "newPassword789"
}
```

**Réponse:**
```
Mot de passe réinitialisé avec succès
```

⚠️ **Note:** Cette fonctionnalité est désactivée pour les comptes administrateurs.

---

## 👤 API Client

### Profil Client

#### 1. Récupérer mon profil

**GET** `http://localhost:8080/api/clients/me`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Réponse:**
```json
{
  "id": 1,
  "nom": "Doe",
  "prenom": "John",
  "email": "john.doe@example.com",
  "dateNaissance": "1990-05-15",
  "sexe": "M",
  "adresse": "123 Rue de Paris, 75001 Paris",
  "telephone": "+33 6 12 34 56 78",
  "nationalite": "Française",
  "actif": true
}
```

---

#### 2. Mettre à jour mon profil

**PUT** `http://localhost:8080/api/clients/{id}`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Body:**
```json
{
  "nom": "Doe",
  "prenom": "John",
  "email": "john.doe.updated@example.com",
  "dateNaissance": "1990-05-15",
  "sexe": "M",
  "adresse": "456 Avenue des Champs, 75008 Paris",
  "telephone": "+33 6 98 76 54 32",
  "nationalite": "Française"
}
```

---

### Gestion des Comptes

#### 3. Lister mes comptes

**GET** `http://localhost:8080/api/comptes/me`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Réponse:**
```json
[
  {
    "numeroIban": "TG53123456789012345678901234",
    "numeroCompte": "TG53123456789012345678901234",
    "solde": 5000.00,
    "dateOuverture": "2024-01-15",
    "actif": true,
    "typeCompte": "COURANT"
  },
  {
    "numeroIban": "TG53987654321098765432109876",
    "numeroCompte": "TG53987654321098765432109876",
    "solde": 15000.00,
    "dateOuverture": "2024-02-20",
    "actif": true,
    "typeCompte": "EPARGNE"
  }
]
```

---

#### 4. Créer un nouveau compte

**POST** `http://localhost:8080/api/comptes/me`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Body:**
```json
{
  "typeCompte": "EPARGNE"
}
```

**Valeurs possibles pour typeCompte:** `COURANT` ou `EPARGNE`

**Réponse:**
```json
{
  "numeroIban": "TG53112233445566778899001122",
  "numeroCompte": "TG53112233445566778899001122",
  "solde": 0.00,
  "dateOuverture": "2026-01-23",
  "actif": true,
  "typeCompte": "EPARGNE"
}
```

---

#### 5. Consulter un compte spécifique

**GET** `http://localhost:8080/api/comptes/{numeroIban}`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Exemple:** `http://localhost:8080/api/comptes/TG53123456789012345678901234`

**Réponse:**
```json
{
  "numeroIban": "TG53123456789012345678901234",
  "numeroCompte": "TG53123456789012345678901234",
  "solde": 5000.00,
  "dateOuverture": "2024-01-15",
  "actif": true,
  "typeCompte": "COURANT"
}
```

---

#### 6. Supprimer mon compte

**DELETE** `http://localhost:8080/api/comptes/me/{numeroIban}`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Exemple:** `http://localhost:8080/api/comptes/me/TG53123456789012345678901234`

⚠️ **Note:** Le compte doit avoir un solde nul pour être supprimé.

---

### Opérations Bancaires

#### 7. Effectuer un dépôt

**POST** `http://localhost:8080/api/operations/depot`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Body:**
```json
{
  "numeroIban": "TG53123456789012345678901234",
  "montant": 1000.00,
  "description": "Dépôt de salaire"
}
```

**Réponse:** `204 No Content`

---

#### 8. Effectuer un retrait

**POST** `http://localhost:8080/api/operations/retrait`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Body:**
```json
{
  "numeroIban": "TG53123456789012345678901234",
  "montant": 500.00,
  "description": "Retrait DAB"
}
```

**Contraintes:**
- Solde suffisant requis
- Montant maximum: 1,000,000 FCFA

**Réponse:** `204 No Content`

---

#### 9. Effectuer un virement

**POST** `http://localhost:8080/api/operations/virement`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Body:**
```json
{
  "sourceIban": "TG53123456789012345678901234",
  "destinationIban": "TG53987654321098765432109876",
  "montant": 250.00,
  "description": "Virement pour loyer"
}
```

**Contraintes:**
- Les deux comptes doivent être différents
- Solde suffisant requis
- Montant maximum: 1,000,000 FCFA
- Seul le propriétaire du compte source peut effectuer le virement

**Réponse:** `204 No Content`

---

#### 10. Consulter l'historique des transactions d'un compte

**GET** `http://localhost:8080/api/operations/compte/{numeroIban}`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Paramètres de pagination (optionnels):**
- `page`: numéro de page (défaut: 0)
- `size`: nombre d'éléments par page (défaut: 20)

**Exemple:** `http://localhost:8080/api/operations/compte/TG53123456789012345678901234?page=0&size=10`

**Réponse:**
```json
{
  "transactions": [
    {
      "id": 1,
      "type": "DEPOT",
      "montant": 1000.00,
      "dateTransaction": "2026-01-23T10:30:00",
      "dateOperation": "2026-01-23T10:30:00",
      "description": "Dépôt de salaire",
      "compteSource": {
        "numeroIban": "TG53123456789012345678901234",
        "solde": 6000.00
      },
      "compteDestination": null
    },
    {
      "id": 2,
      "type": "VIREMENT",
      "montant": 250.00,
      "dateTransaction": "2026-01-23T14:15:00",
      "dateOperation": "2026-01-23T14:15:00",
      "description": "Virement pour loyer",
      "compteSource": {
        "numeroIban": "TG53123456789012345678901234",
        "solde": 5750.00
      },
      "compteDestination": {
        "numeroIban": "TG53987654321098765432109876",
        "solde": 15250.00
      }
    }
  ],
  "currentPage": 0,
  "totalItems": 15,
  "totalPages": 2
}
```

---

### Relevés Bancaires

#### 11. Générer un relevé de compte par période

**GET** `http://localhost:8080/api/releves/{numeroIban}/periode`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Paramètres:**
- `dateDebut`: date de début (format: yyyy-MM-dd)
- `dateFin`: date de fin (format: yyyy-MM-dd)

**Exemple:** `http://localhost:8080/api/releves/TG53123456789012345678901234/periode?dateDebut=2026-01-01&dateFin=2026-01-31`

**Réponse:**
```json
{
  "numeroCompte": "TG53123456789012345678901234",
  "nomTitulaire": "John Doe",
  "dateDebut": "2026-01-01",
  "dateFin": "2026-01-31",
  "soldeInitial": 5000.00,
  "soldeFinal": 5750.00,
  "totalDepots": 1000.00,
  "totalRetraits": 500.00,
  "totalVirementsRecus": 500.00,
  "totalVirementsEnvoyes": 250.00,
  "transactions": [
    {
      "date": "2026-01-23",
      "type": "DEPOT",
      "description": "Dépôt de salaire",
      "montant": 1000.00,
      "solde": 6000.00
    }
  ]
}
```

---

#### 12. Télécharger un relevé PDF

**GET** `http://localhost:8080/api/releves/{numeroIban}/pdf`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Paramètres:**
- `dateDebut`: date de début (format: yyyy-MM-dd)
- `dateFin`: date de fin (format: yyyy-MM-dd)

**Exemple:** `http://localhost:8080/api/releves/TG53123456789012345678901234/pdf?dateDebut=2026-01-01&dateFin=2026-01-31`

**Réponse:** Fichier PDF (Content-Type: application/pdf)

💡 **Astuce Postman:** Cliquez sur "Send and Download" pour sauvegarder le PDF

---

## 👨‍💼 API Admin

⚠️ **Important:** Toutes ces requêtes nécessitent un token d'administrateur.

### Statistiques

#### 1. Récupérer les statistiques globales

**GET** `http://localhost:8080/api/admin/statistics`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Réponse:**
```json
{
  "totalClients": 150,
  "clientsActifs": 145,
  "clientsInactifs": 5,
  "totalComptes": 280,
  "comptesActifs": 275,
  "comptesInactifs": 5,
  "totalTransactions": 5420,
  "montantTotalTransactions": 12500000.00,
  "soldeTotalClients": 8750000.00
}
```

---

#### 2. Statistiques d'activité des transactions

**GET** `http://localhost:8080/api/admin/statistics/activity`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Paramètres:**
- `months`: nombre de mois à récupérer (défaut: 6)

**Exemple:** `http://localhost:8080/api/admin/statistics/activity?months=12`

**Réponse:**
```json
[
  {
    "month": "2025-01",
    "count": 234
  },
  {
    "month": "2025-02",
    "count": 256
  },
  {
    "month": "2025-03",
    "count": 298
  }
]
```

---

### Gestion des Clients

#### 3. Lister tous les clients

**GET** `http://localhost:8080/api/admin/clients`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Paramètres de pagination:**
- `page`: numéro de page (défaut: 0)
- `size`: éléments par page (défaut: 50)
- `sortBy`: champ de tri (défaut: "id")
- `sortDir`: direction (asc/desc, défaut: "asc")

**Exemple:** `http://localhost:8080/api/admin/clients?page=0&size=20&sortBy=nom&sortDir=asc`

**Réponse:**
```json
{
  "clients": [
    {
      "id": 1,
      "nom": "Doe",
      "prenom": "John",
      "email": "john.doe@example.com",
      "dateNaissance": "1990-05-15",
      "sexe": "M",
      "adresse": "123 Rue de Paris",
      "telephone": "+33 6 12 34 56 78",
      "nationalite": "Française",
      "actif": true
    }
  ],
  "currentPage": 0,
  "totalItems": 150,
  "totalPages": 8
}
```

---

#### 4. Détails d'un client spécifique

**GET** `http://localhost:8080/api/admin/clients/{id}`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Exemple:** `http://localhost:8080/api/admin/clients/1`

**Réponse:**
```json
{
  "client": {
    "id": 1,
    "nom": "Doe",
    "prenom": "John",
    "email": "john.doe@example.com",
    "dateNaissance": "1990-05-15",
    "sexe": "M",
    "adresse": "123 Rue de Paris",
    "telephone": "+33 6 12 34 56 78",
    "nationalite": "Française",
    "actif": true
  },
  "comptes": [
    {
      "numeroIban": "TG53123456789012345678901234",
      "solde": 5750.00,
      "typeCompte": "COURANT",
      "actif": true
    }
  ]
}
```

---

#### 5. Activer/Désactiver un client

**PUT** `http://localhost:8080/api/admin/clients/{id}/toggle-status`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Exemple:** `http://localhost:8080/api/admin/clients/1/toggle-status`

**Réponse:**
```json
{
  "id": 1,
  "nom": "Doe",
  "prenom": "John",
  "email": "john.doe@example.com",
  "actif": false
}
```

⚠️ **Note:** Cette action désactive/réactive également le compte utilisateur associé.

---

#### 6. Créer un nouveau client

**POST** `http://localhost:8080/api/admin/clients`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Body:**
```json
{
  "username": "newclient",
  "password": "password123",
  "email": "new.client@example.com",
  "nom": "Nouveau",
  "prenom": "Client",
  "dateNaissance": "1995-03-10",
  "sexe": "F",
  "adresse": "789 Boulevard du Test",
  "telephone": "+33 7 11 22 33 44",
  "nationalite": "Française"
}
```

**Réponse:**
```json
{
  "id": 150,
  "nom": "Nouveau",
  "prenom": "Client",
  "email": "new.client@example.com",
  "actif": true
}
```

---

#### 7. Mettre à jour un client

**PUT** `http://localhost:8080/api/admin/clients/{id}`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Body:**
```json
{
  "nom": "Nouveau",
  "prenom": "Client",
  "email": "new.client@example.com",
  "dateNaissance": "1995-03-10",
  "sexe": "F",
  "adresse": "789 Boulevard du Test Modifié",
  "telephone": "+33 7 11 22 33 44",
  "nationalite": "Française"
}
```

---

#### 8. Supprimer un client

**DELETE** `http://localhost:8080/api/admin/clients/{id}`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Exemple:** `http://localhost:8080/api/admin/clients/5`

**Réponse:** `204 No Content`

---

### Gestion des Comptes

#### 9. Lister tous les comptes

**GET** `http://localhost:8080/api/comptes`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Réponse:**
```json
[
  {
    "id": 1,
    "numeroIban": "TG53123456789012345678901234",
    "typeCompte": "COURANT",
    "dateCreation": "2024-01-15",
    "solde": 5750.00,
    "clientId": 1,
    "actif": true
  }
]
```

---

#### 10. Créer un compte pour un client

**POST** `http://localhost:8080/api/comptes`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Body:**
```json
{
  "clientId": 1,
  "typeCompte": "EPARGNE"
}
```

**Valeurs possibles pour typeCompte:** `COURANT` ou `EPARGNE`

**Réponse:**
```json
{
  "id": 10,
  "numeroIban": "TG53112233445566778899001122",
  "typeCompte": "EPARGNE",
  "dateCreation": "2026-01-23",
  "solde": 0.00,
  "clientId": 1,
  "actif": true
}
```

---

#### 11. Clôturer un compte

**PUT** `http://localhost:8080/api/admin/comptes/{numeroIban}/cloture`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Exemple:** `http://localhost:8080/api/admin/comptes/TG53123456789012345678901234/cloture`

**Réponse:**
```json
{
  "numeroIban": "TG53123456789012345678901234",
  "actif": false,
  "solde": 0.00
}
```

⚠️ **Contraintes:**
- Le solde du compte doit être exactement égal à 0
- Cette action est irréversible

---

### Opérations Bancaires Admin

#### 12. Effectuer un dépôt pour un client

**POST** `http://localhost:8080/api/admin/operations/depot`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Body:**
```json
{
  "numeroIban": "TG53123456789012345678901234",
  "montant": 1000.00,
  "description": "Dépôt administratif"
}
```

**Réponse:** `204 No Content`

---

#### 13. Effectuer un retrait pour un client

**POST** `http://localhost:8080/api/admin/operations/retrait`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Body:**
```json
{
  "numeroIban": "TG53123456789012345678901234",
  "montant": 500.00,
  "description": "Retrait administratif"
}
```

**Réponse:** `204 No Content`

---

#### 14. Effectuer un virement pour un client

**POST** `http://localhost:8080/api/admin/operations/virement`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Body:**
```json
{
  "compteSourceIban": "TG53123456789012345678901234",
  "compteDestinationIban": "TG53987654321098765432109876",
  "montant": 750.00,
  "description": "Virement administratif"
}
```

**Réponse:** `204 No Content`

---

### Gestion des Transactions

#### 15. Lister toutes les transactions

**GET** `http://localhost:8080/api/admin/transactions`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Paramètres:**
- `page`: numéro de page (défaut: 0)
- `size`: éléments par page (défaut: 50)
- `sortBy`: champ de tri (défaut: "dateOperation")
- `sortDir`: direction (défaut: "desc")

**Exemple:** `http://localhost:8080/api/admin/transactions?page=0&size=100&sortBy=montant&sortDir=desc`

**Réponse:**
```json
{
  "transactions": [
    {
      "id": 1,
      "type": "VIREMENT",
      "montant": 1500.00,
      "dateTransaction": "2026-01-23T10:30:00",
      "dateOperation": "2026-01-23T10:30:00",
      "description": "Virement inter-compte",
      "compteSource": {
        "numeroIban": "TG53123456789012345678901234"
      },
      "compteDestination": {
        "numeroIban": "TG53987654321098765432109876"
      }
    }
  ],
  "currentPage": 0,
  "totalItems": 5420,
  "totalPages": 55
}
```

---

#### 16. Activités d'un client spécifique

**GET** `http://localhost:8080/api/admin/clients/{id}/activities`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Paramètres:**
- `page`: numéro de page (défaut: 0)
- `size`: éléments par page (défaut: 20)

**Exemple:** `http://localhost:8080/api/admin/clients/1/activities?page=0&size=10`

**Réponse:**
```json
{
  "activities": [
    {
      "id": 1,
      "type": "DEPOT",
      "montant": 1000.00,
      "dateOperation": "2026-01-23T10:30:00",
      "description": "Dépôt de salaire"
    }
  ],
  "currentPage": 0,
  "totalItems": 45,
  "totalPages": 5
}
```

---

### Profil Admin

#### 17. Consulter mon profil admin

**GET** `http://localhost:8080/api/admin/profile/me`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Réponse:**
```json
{
  "id": 1,
  "username": "admin",
  "email": "admin@egabank.com",
  "role": "ROLE_ADMIN"
}
```

---

#### 18. Mettre à jour mon profil admin

**PUT** `http://localhost:8080/api/admin/profile/me`

**Headers:**
```
Authorization: Bearer {{adminToken}}
```

**Body:**
```json
{
  "username": "admin",
  "email": "admin.updated@egabank.com"
}
```

---

## 🔧 Variables d'environnement

### Configuration Postman

Créez un environnement Postman avec les variables suivantes :

```json
{
  "baseUrl": "http://localhost:8080",
  "token": "",
  "adminToken": "",
  "clientId": "",
  "numeroIban": "",
  "dateDebut": "2026-01-01",
  "dateFin": "2026-01-31"
}
```

### Script de récupération automatique du token

Ajoutez ce script dans l'onglet **Tests** de vos requêtes de login :

```javascript
// Récupérer le token de la réponse
var jsonData = pm.response.json();

// Sauvegarder le token dans les variables d'environnement
if (jsonData.role === "ROLE_ADMIN") {
    pm.environment.set("adminToken", jsonData.token);
} else {
    pm.environment.set("token", jsonData.token);
}

// Afficher un message de confirmation
console.log("Token sauvegardé: " + jsonData.token.substring(0, 20) + "...");
```

---

## 📊 Codes de réponse HTTP

| Code | Signification | Description |
|------|--------------|-------------|
| 200 | OK | Requête réussie |
| 201 | Created | Ressource créée |
| 204 | No Content | Opération réussie sans contenu |
| 400 | Bad Request | Données invalides |
| 401 | Unauthorized | Token manquant ou invalide |
| 403 | Forbidden | Accès refusé |
| 404 | Not Found | Ressource non trouvée |
| 500 | Internal Error | Erreur serveur |

---

## 🚀 Scénarios de test complets

### Scénario 1 : Parcours Client Complet

1. **Se connecter** → POST `http://localhost:8080/api/auth/login` (utiliser les identifiants fournis par l'admin)
2. **Consulter mon profil** → GET `http://localhost:8080/api/clients/me`
3. **Lister mes comptes** → GET `http://localhost:8080/api/comptes/me`
4. **Créer un compte épargne** → POST `http://localhost:8080/api/comptes/me` (typeCompte: EPARGNE)
5. **Effectuer un dépôt** → POST `http://localhost:8080/api/operations/depot`
6. **Effectuer un virement** → POST `http://localhost:8080/api/operations/virement`
7. **Consulter les transactions** → GET `http://localhost:8080/api/operations/compte/{numeroIban}`
8. **Générer un relevé** → GET `http://localhost:8080/api/releves/{numeroIban}/periode`
9. **Télécharger le PDF** → GET `http://localhost:8080/api/releves/{numeroIban}/pdf`
10. **Changer mon mot de passe** → POST `http://localhost:8080/api/auth/change-password`

---

### Scénario 2 : Gestion Admin

1. **Se connecter en tant qu'admin** → POST `/api/auth/login`
2. **Consulter les statistiques** → GET `http://localhost:8080/api/admin/statistics`
3. **Créer un nouveau client** → POST `http://localhost:8080/api/admin/clients`
4. **Créer un compte pour ce client** → POST `http://localhost:8080/api/comptes` (avec clientId)
5. **Lister tous les clients** → GET `http://localhost:8080/api/admin/clients`
6. **Voir les détails d'un client** → GET `http://localhost:8080/api/admin/clients/{id}`
7. **Lister toutes les transactions** → GET `http://localhost:8080/api/admin/transactions`
8. **Activer/Désactiver un client** → PUT `http://localhost:8080/api/admin/clients/{id}/toggle-status`
9. **Clôturer un compte** → PUT `http://localhost:8080/api/admin/comptes/{numeroIban}/cloture`
10. **Effectuer des opérations pour les clients** → POST `http://localhost:8080/api/admin/operations/*`
5. **Consulter toutes les transactions** → GET `http://localhost:8080/api/admin/transactions`
6. **Désactiver un client** → PUT `http://localhost:8080/api/admin/clients/{id}/toggle-status`
7. **Clôturer un compte** → PUT `http://localhost:8080/api/admin/comptes/{numeroIban}/cloture`
8. **Consulter les activités mensuelles** → GET `http://localhost:8080/api/admin/statistics/activity`

---

## 💡 Bonnes pratiques

1. **Toujours inclure le token** dans l'header `Authorization` pour les requêtes authentifiées
2. **Vérifier les dates** au format `yyyy-MM-dd` pour les relevés
3. **Respecter les limites** : montant maximum de 1,000,000 FCFA par transaction
4. **Tester la pagination** en variant les paramètres `page` et `size`
5. **Utiliser les variables d'environnement** pour éviter les répétitions
6. **Sauvegarder les tokens** automatiquement avec les scripts Tests

---

## 🔍 Dépannage

### Erreur 401 Unauthorized
- Vérifiez que le token est valide et non expiré
- Rafraîchissez le token avec `http://localhost:8080/api/auth/refresh`
- Reconnectez-vous si nécessaire

### Erreur 403 Forbidden
- Vérifiez que vous avez les bonnes permissions (ADMIN vs CLIENT)
- Assurez-vous d'utiliser le bon token (adminToken vs token)

### Erreur 400 Bad Request
- Vérifiez le format JSON du body
- Validez les champs obligatoires
- Vérifiez les formats de dates et montants

### Erreur 404 Not Found
- Vérifiez l'URL et les paramètres
- Assurez-vous que la ressource existe (compte, client, transaction)

---

## 📝 Notes importantes

- **Port par défaut**: 8080
- **Format des dates**: yyyy-MM-dd
- **Format des montants**: décimal (ex: 1000.00)
- **IBAN**: format TG53 suivi de 24 chiffres (28 caractères au total)
- **Mot de passe**: minimum 6 caractères
- **Types de compte**: COURANT ou EPARGNE
- **Types de transaction**: DEPOT, RETRAIT, VIREMENT

---

**Version**: 1.0  
**Dernière mise à jour**: Janvier 2026  
**Contact**: admin@egabank.com
