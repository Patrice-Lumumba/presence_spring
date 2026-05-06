# Centre Linguistique Bruxelles — Backend Microservices

## Architecture

```
api-gateway        :8080  → Point d'entrée unique, validation JWT
service-auth       :8081  → Authentification, tokens JWT/Refresh
service-utilisateurs :8082 → Étudiants, enseignants, bénévoles
service-cours      :8083  → Cours, sessions, inscriptions
service-qr         :8084  → Génération & validation QR anti-fraude
service-presences  :8085  → Enregistrement & historique présences
service-notifications :8086 → WhatsApp + SMS rappels
service-attestations :8087 → Génération PDF attestations
service-sync-filemaker :8088 → Synchronisation Claris FileMaker
```

## Prérequis
- Java 21
- Gradle 8+
- Docker & Docker Compose
- PostgreSQL 16 (via Docker)

## Démarrage rapide

```bash
# 1. Cloner et configurer
cp .env.example .env
# Éditer .env avec vos vraies valeurs

# 2. Lancer tout l'environnement
docker-compose up -d

# 3. Vérifier la santé
curl http://localhost:8080/health
```

## Démarrage en développement (sans Docker)

```bash
# Lancer PostgreSQL local
docker-compose up -d postgres-auth postgres-utilisateurs postgres-cours postgres-presences postgres-notifications

# Lancer chaque service
cd service-auth && ./gradlew bootRun &
cd service-utilisateurs && ./gradlew bootRun &
cd service-qr && ./gradlew bootRun &
cd service-presences && ./gradlew bootRun &
cd service-notifications && ./gradlew bootRun &
cd service-attestations && ./gradlew bootRun &
cd service-cours && ./gradlew bootRun &
cd api-gateway && ./gradlew bootRun
```

## API Principales

### Authentification
```
POST /api/auth/register   → Créer un compte
POST /api/auth/login      → Connexion → { accessToken, refreshToken }
POST /api/auth/refresh    → Renouveler le token
POST /api/auth/logout     → Déconnexion
```

### Présences
```
POST /api/presences/scan             → Scanner un QR (étudiant)
POST /api/presences/manuelle         → Saisie admin
GET  /api/presences/utilisateur/{id} → Historique utilisateur
GET  /api/presences/session/{id}     → Liste présents par session
GET  /api/presences/utilisateur/{id}/periode?debut=&fin= → Par période
```

### QR Code
```
POST /api/qr/generer                      → Générer un QR
POST /api/qr/sessions/{id}/activer        → Activer rotation auto
POST /api/qr/sessions/{id}/desactiver     → Arrêter rotation
```

### Attestations
```
POST /api/attestations/generer → Générer un PDF attestation
```

### Synchronisation FileMaker
```
POST /api/sync/filemaker → Déclencher sync manuelle
```

## Sécurité
- Tous les endpoints (sauf /api/auth/*) nécessitent `Authorization: Bearer <token>`
- L'API Gateway valide chaque token auprès de service-auth
- Les headers `X-User-Id` et `X-User-Role` sont propagés aux services

## Structure du projet
```
centre-linguistique/
├── docker-compose.yml
├── api-gateway/
├── service-auth/
├── service-utilisateurs/
├── service-cours/
├── service-presences/
├── service-qr/
├── service-notifications/
├── service-attestations/
└── service-sync-filemaker/
```
