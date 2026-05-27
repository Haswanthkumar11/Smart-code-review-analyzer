# 🔍 Smart Code Review & Quality Analyzer

A full-stack enterprise-grade application for automated code quality analysis, integrating **GitHub API** and **SonarQube** to deliver real-time insights, risk scoring, and PDF reports — built with Spring Boot + React.

---

## 📸 Features

| Feature | Description |
|---|---|
| 🔐 JWT Authentication | Secure login/register with role-based access (Admin, Reviewer, Developer) |
| 📦 Repository Management | Add, view, delete GitHub repositories |
| 🔗 GitHub API Integration | Fetch repos, pull requests, commits; PR risk scoring |
| 📊 SonarQube Integration | Trigger scans, fetch bugs, vulnerabilities, coverage, code smells |
| 📈 Analytics Dashboard | Weekly trends, coverage charts, team productivity metrics |
| 🏥 Health Score | Per-repo grade (A–F) with actionable recommendations |
| 📄 PDF Reports | Download full scan history as PDF |
| 🐳 Docker + CI/CD | Fully dockerized; GitHub Actions pipeline |
| 📝 Swagger UI | Auto-generated API docs at `/swagger-ui.html` |

---

## 🏗 Architecture

```
React Frontend (port 3000)
        │
        ▼
Spring Boot REST API (port 8080)
        │
   ┌────┼────────┐
   ▼    ▼        ▼
GitHub SonarQube MySQL
  API   API      DB
```

---

## 🛠 Tech Stack

**Backend:** Java 17, Spring Boot 3.2, Spring Security (JWT), Spring Data JPA, MySQL, iText PDF, Springdoc OpenAPI

**Frontend:** React 18, React Router 6, Axios, Recharts, React Hot Toast

**DevOps:** Docker, Docker Compose, GitHub Actions, Nginx

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Node.js 18+
- MySQL 8
- SonarQube (or use Docker Compose)
- GitHub Personal Access Token

### Option A — Docker Compose (Recommended)

```bash
# Clone the repo
git clone https://github.com/YOUR_USERNAME/smart-code-review-analyzer.git
cd smart-code-review-analyzer

# Set your tokens
export GITHUB_TOKEN=ghp_your_token_here
export SONAR_TOKEN=your_sonarqube_token

# Start everything
docker compose up --build
```

Access:
- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- SonarQube: http://localhost:9000 (admin/admin)
- Swagger UI: http://localhost:8080/swagger-ui.html

---

### Option B — Manual Setup

#### Backend

```bash
cd backend

# Update src/main/resources/application.properties with your DB and tokens

mvn clean install
mvn spring-boot:run
```

#### Frontend

```bash
cd frontend
npm install
npm start
```

---

## 📡 API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login, get JWT |

### Repositories
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/repository/add` | Add a repository |
| GET | `/api/repository/all` | List all repositories |
| GET | `/api/repository/{id}` | Get one repository |
| DELETE | `/api/repository/{id}` | Delete repository |

### Analysis
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/analysis/trigger/{id}` | Run SonarQube scan |
| GET | `/api/analysis/reports/{id}` | Get scan history |
| GET | `/api/analysis/latest/{id}` | Latest report |
| GET | `/api/analysis/health/{id}` | Health score + grade |
| GET | `/api/analysis/github/pulls/{owner}/{repo}` | PR risk analysis |
| GET | `/api/analysis/github/commits/{owner}/{repo}` | Recent commits |

### Analytics
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/analytics/dashboard` | Summary metrics |
| GET | `/api/analytics/trend?weeks=8` | Weekly trend data |
| GET | `/api/analytics/productivity` | Team productivity |

### Reports
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reports/pdf/{id}` | Download PDF report |

---

## 🗄 Database Schema

```sql
users              repositories         analysis_reports
─────────────────  ───────────────────  ────────────────────────
id                 id                   id
username           repo_name            coverage
email              github_url           bugs
password           branch               vulnerabilities
role               owner                code_smells
created_at         repo_key             duplicated_lines_density
                   last_analyzed        maintainability_score
                   user_id (FK)         reliability_rating
                                        security_rating
                                        lines_of_code
                                        quality_gate_status
                                        risk_score
                                        sonar_project_key
                                        scanned_at
                                        repository_id (FK)
```

---

## 🔧 Configuration

Edit `backend/src/main/resources/application.properties`:

```properties
# GitHub — create at https://github.com/settings/tokens
github.api.token=ghp_your_token_here

# SonarQube — get from SonarQube > My Account > Security
sonar.api.base-url=http://localhost:9000
sonar.api.token=your_sonar_token

# Email alerts (optional)
spring.mail.username=your@gmail.com
spring.mail.password=your_app_password
```

---

## ✅ Running Tests

```bash
# Backend (JUnit + Mockito)
cd backend && mvn test

# Frontend
cd frontend && npm test
```

---

## 🔮 Future Enhancements

- [ ] AI-powered code improvement suggestions (LLM integration)
- [ ] WebSocket real-time scan progress notifications
- [ ] GitHub OAuth login
- [ ] Kubernetes deployment manifests
- [ ] Microservice split (auth-service, analysis-service)
- [ ] Team collaboration & comment threads on reports
- [ ] Slack/Teams notification integration

---

## 👤 Author

Built as a portfolio project demonstrating enterprise Java + React full-stack architecture.

**Tech highlights:** JWT Auth · RESTful APIs · SonarQube · GitHub API · Docker · CI/CD · JUnit/Mockito · Recharts · iText PDF
