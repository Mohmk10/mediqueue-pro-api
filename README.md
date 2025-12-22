# 🏥 MediQueue Pro API

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)](https://openjdk.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=for-the-badge&logo=postgresql)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-Upstash-red?style=for-the-badge&logo=redis)](https://upstash.com/)
[![Render](https://img.shields.io/badge/Render-Deploy-46E3B7?style=for-the-badge&logo=render)](https://render.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)](LICENSE)

> Plateforme moderne de gestion de rendez-vous médicaux avec file d'attente virtuelle en temps réel et prédiction des no-shows par Machine Learning.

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
│              mediqueue-pro-api (Render)                          │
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
| **Déploiement** | Render.com |

---

## 📦 Modules

| Module | Description |
|--------|-------------|
| **common** | Configuration, exceptions, utilitaires |
| **security** | Authentification JWT, rôles |
| **user** | Patients, médecins, secrétaires |
| **clinic** | Gestion des cabinets |
| **schedule** | Horaires, congés, créneaux |
| **appointment** | CRUD rendez-vous |
| **queue** | File d'attente temps réel |
| **reminder** | Rappels multi-canal |
| **preconsultation** | Formulaires symptômes |
| **noshow** | Prédiction ML absences |
| **waitlist** | Liste d'attente automatique |
| **analytics** | Dashboard, métriques |

---

## 🚀 Installation

### Prérequis

- Java 21+
- Maven 3.9+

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

## ⚙️ Variables d'environnement

| Variable | Description | Requis |
|----------|-------------|--------|
| `DATABASE_URL` | URL JDBC PostgreSQL | ✅ |
| `DATABASE_USERNAME` | Utilisateur DB | ✅ |
| `DATABASE_PASSWORD` | Mot de passe DB | ✅ |
| `REDIS_URL` | URL Redis (rediss://) | ✅ |
| `JWT_SECRET` | Clé secrète JWT (base64) | ✅ |
| `MAIL_PASSWORD` | API Key Resend | ⚠️ |
| `SMS_API_KEY` | API Key AfricasTalking | ⚠️ |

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

### File d'attente

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/api/v1/queue/check-in/{id}` | Arrivée patient |
| GET | `/api/v1/queue/state/{doctorId}` | État file |
| WS | `/ws/queue` | WebSocket temps réel |

📚 **Documentation API** : `/swagger-ui.html`

---

## 🧪 Tests

```bash
./mvnw test
```

**443 tests** ✅

---

## 🚢 Déploiement sur Render

1. Fork/clone ce repo
2. Créer un compte sur [Render.com](https://render.com)
3. New > Web Service > Connect GitHub repo
4. Configurer les variables d'environnement
5. Deploy

---

## 👨‍💻 Auteur

**Mohamed Makan Kouyaté**

[![GitHub](https://img.shields.io/badge/GitHub-Mohmk10-black?style=flat-square&logo=github)](https://github.com/Mohmk10)

---

## 📄 License

MIT License - voir [LICENSE](LICENSE)
