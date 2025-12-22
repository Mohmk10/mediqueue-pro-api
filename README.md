# 🏥 MediQueue Pro API

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)](https://openjdk.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=for-the-badge&logo=postgresql)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-Upstash-red?style=for-the-badge&logo=redis)](https://upstash.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)](LICENSE)

> Plateforme moderne de gestion de rendez-vous médicaux avec file d'attente virtuelle en temps réel et prédiction des no-shows par Machine Learning.

---

## 📋 Table des matières

- [✨ Fonctionnalités](#-fonctionnalités)
- [🏗️ Architecture](#️-architecture)
- [🛠️ Stack Technique](#️-stack-technique)
- [📦 Modules](#-modules)
- [🚀 Installation](#-installation)
- [⚙️ Configuration](#️-configuration)
- [📡 API Endpoints](#-api-endpoints)
- [🧪 Tests](#-tests)
- [🚢 Déploiement](#-déploiement)
- [📄 License](#-license)

---

## ✨ Fonctionnalités

### 👥 Gestion des utilisateurs
- Multi-rôles : Patient, Médecin, Secrétaire, Admin
- Authentification JWT sécurisée
- Vérification email et téléphone

### 📅 Gestion des rendez-vous
- Prise de RDV en ligne
- Créneaux dynamiques selon disponibilités
- Historique complet des consultations

### ⏱️ File d'attente temps réel
- Position en temps réel via WebSocket
- Temps d'attente estimé
- Notifications "C'est votre tour"

### 🔔 Système de rappels
- Rappels automatiques J-2, J-1, H-2
- Multi-canal : Email, SMS, Push
- Confirmation de présence

### 🧠 Prédiction No-Show (ML)
- Score de risque d'absence
- Facteurs : historique, météo, jour, heure
- Alertes pour patients à risque

### 📝 Pré-consultation
- Formulaires de symptômes
- Upload de documents médicaux
- Templates personnalisables par spécialité

### 📊 Analytics
- Dashboard temps réel
- Statistiques de performance
- Taux de remplissage et no-shows

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         FRONTEND                                 │
│                    Angular 18 + PWA                              │
│              mediqueue-pro-web (Vercel)                          │
└─────────────────────────┬───────────────────────────────────────┘
                          │ HTTPS + WebSocket (WSS)
┌─────────────────────────▼───────────────────────────────────────┐
│                         BACKEND                                  │
│                  Spring Boot 3.4.1 + Java 21                     │
│              mediqueue-pro-api (Railway)                         │
│                                                                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐           │
│  │ REST API     │  │  WebSocket   │  │  Schedulers  │           │
│  │ Controllers  │  │   STOMP      │  │    Jobs      │           │
│  └──────────────┘  └──────────────┘  └──────────────┘           │
└─────────────────────────┬───────────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────────┐
│                      SERVICES EXTERNES                           │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐              │
│  │  Neon.tech  │  │   Upstash   │  │   Resend    │              │
│  │ PostgreSQL  │  │    Redis    │  │   Emails    │              │
│  └─────────────┘  └─────────────┘  └─────────────┘              │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🛠️ Stack Technique

| Catégorie | Technologie |
|-----------|-------------|
| **Backend** | Spring Boot 3.4.1, Java 21 |
| **Base de données** | PostgreSQL 16 (Neon.tech) |
| **Cache** | Redis (Upstash) |
| **Sécurité** | Spring Security, JWT |
| **WebSocket** | STOMP over SockJS |
| **Email** | Resend API |
| **SMS** | AfricasTalking |
| **Documentation** | OpenAPI 3 / Swagger |
| **Tests** | JUnit 5, Mockito, AssertJ |
| **CI/CD** | GitHub Actions, Railway |

---

## 📦 Modules

| Module | Description | Fichiers |
|--------|-------------|----------|
| **common** | Configuration, exceptions, utilitaires | 33 |
| **security** | Authentification JWT, rôles | 17 |
| **user** | Patients, médecins, secrétaires | 18 |
| **clinic** | Gestion des cabinets | 8 |
| **schedule** | Horaires, congés, créneaux | 17 |
| **appointment** | CRUD rendez-vous | 13 |
| **queue** | File d'attente temps réel | 10 |
| **reminder** | Rappels multi-canal | 12 |
| **preconsultation** | Formulaires symptômes | 11 |
| **noshow** | Prédiction ML absences | 9 |
| **waitlist** | Liste d'attente automatique | 7 |
| **analytics** | Dashboard, métriques | 7 |

**Total : 162 fichiers Java**

---

## 🚀 Installation

### Prérequis

- Java 21+
- Maven 3.9+
- PostgreSQL 16+ (ou compte Neon.tech)
- Redis (ou compte Upstash)

### Cloner le projet

```bash
git clone https://github.com/Mohmk10/mediqueue-pro-api.git
cd mediqueue-pro-api
```

### Configurer l'environnement

```bash
cp .env.example .env
# Éditer .env avec vos credentials
```

### Lancer en développement

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

L'API sera disponible sur **http://localhost:8080**

---

## ⚙️ Configuration

### Variables d'environnement

| Variable | Description | Requis |
|----------|-------------|--------|
| `DATABASE_URL` | URL JDBC PostgreSQL | ✅ |
| `DATABASE_USERNAME` | Utilisateur DB | ✅ |
| `DATABASE_PASSWORD` | Mot de passe DB | ✅ |
| `REDIS_URL` | URL Redis (rediss://) | ✅ |
| `JWT_SECRET` | Clé secrète JWT (base64) | ✅ |
| `MAIL_PASSWORD` | API Key Resend | ⚠️ |
| `SMS_API_KEY` | API Key AfricasTalking | ⚠️ |

### Générer JWT_SECRET

```bash
openssl rand -base64 64
```

---

## 📡 API Endpoints

### Authentification

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/api/v1/auth/register` | Inscription |
| POST | `/api/v1/auth/login` | Connexion |
| POST | `/api/v1/auth/refresh` | Rafraîchir token |

### Rendez-vous

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/api/v1/appointments` | Liste des RDV |
| POST | `/api/v1/appointments` | Créer un RDV |
| GET | `/api/v1/appointments/{id}` | Détails RDV |
| PUT | `/api/v1/appointments/{id}` | Modifier RDV |
| DELETE | `/api/v1/appointments/{id}` | Annuler RDV |

### File d'attente

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/api/v1/queue/check-in/{id}` | Arrivée patient |
| GET | `/api/v1/queue/state/{doctorId}` | État file |
| WS | `/ws/queue` | WebSocket temps réel |

📚 **Documentation complète** : http://localhost:8080/swagger-ui.html

---

## 🧪 Tests

```bash
# Lancer tous les tests
./mvnw test

# Avec couverture
./mvnw test jacoco:report

# Rapport: target/site/jacoco/index.html
```

**Couverture actuelle** : 443 tests ✅

---

## 🚢 Déploiement

### Railway (Recommandé)

1. Connecter le repo GitHub à Railway
2. Configurer les variables d'environnement
3. Railway détecte automatiquement `railway.json`
4. Déploiement automatique à chaque push

### Docker

```bash
# Build
docker build -t mediqueue-pro-api .

# Run
docker run -p 8080:8080 --env-file .env mediqueue-pro-api
```

---

## 👨‍💻 Auteur

**Mohamed Makan Kouyaté**

- 🎓 Projet de mémoire de fin d'études
- 📧 [Contact](mailto:mohmk@email.com)
- 🔗 [LinkedIn](https://linkedin.com/in/mohmk)

---

## 📄 License

Ce projet est sous licence MIT. Voir le fichier [LICENSE](LICENSE) pour plus de détails.

---

<p align="center">
  <img src="https://img.shields.io/badge/Made%20with-☕%20Java-orange?style=for-the-badge" alt="Made with Java">
  <img src="https://img.shields.io/badge/Built%20with-❤️%20Spring-green?style=for-the-badge" alt="Built with Spring">
</p>
