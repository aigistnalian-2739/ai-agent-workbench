# Enterprise AI Agent Workbench
> **CONFIDENTIAL — INTERNAL USE ONLY**

An internal, multi-tenant, stack-aware **AI Agent & Skill Workbench** built as a single **Java 21 / Spring Boot 3.4** application (no Node.js, no Vite, no separate frontend build). Engineers select their active tech stack (Java, Python, IBM Mainframe, Cloud), customize `skill.md` agent instructions on the fly, and collaborate with **multi-agent / sub-agent** orchestrators in one unified workspace.

---

## Key Capabilities

- **Single-Command Run (Zero Vite / Zero Node):** Spring Boot serves both the REST API and the dark-mode workbench UI directly on `http://localhost:8080`.
- **Stack-Aware Workspace (Top Bar):** Hot-swap between `Java`, `Python`, `IBM Mainframe`, and `Cloud / Kubernetes`.
- **User Profile & Preferences (Top Right):** Corporate login profile, default stack selection, and live LLM provider/model configuration.
- **3-Tier `skill.md` Inheritance (Left Rail & Center Editor):** Org baselines loaded from `/skills/*.md` with personal user forks and one-click **Reset Baseline**.
- **Multi-Agent & Sub-Agent Orchestration (Center Chat):** Supervisor agents delegate to specialist sub-agents with collapsible **Execution Trace** cards.
- **Zero-Setup Embedded DB & RAG:** Runs out of the box with **embedded H2** and **embedded local RAG**—just add an OpenAI or Gemini API key (or run in zero-key `demo` mode).
- **Oracle & PostgreSQL Portability:** Pre-configured Spring profiles (`postgres`, `oracle`) and DDL scripts for production deployment.

---

## 1-Minute Quick Start

### Prerequisites
- **Java 21+** and **Maven 3.9+**
- *(Optional)* `OPENAI_API_KEY` or `GEMINI_API_KEY`. If omitted, the app runs in `demo` mode with simulated multi-agent traces.

### Run
```bash
cp .env.example .env
# Optional: set LLM_PROVIDER=openai (or gemini) and your API key in .env

cd backend
mvn spring-boot:run
```
- **Workbench UI:** `http://localhost:8080`
- **H2 Console:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:workbenchdb`, User: `sa`, Password: *(blank)*)

---

## Switching to PostgreSQL or Oracle (Production)

No code changes are required to move off H2. Switch the Spring profile and provide your enterprise database credentials:

### PostgreSQL + `pgvector`
```bash
export SPRING_PROFILES_ACTIVE=postgres
export DB_URL=jdbc:postgresql://your-pg-host:5432/ai_workbench
export DB_USERNAME=workbench_app
export DB_PASSWORD=your_secret
cd backend && mvn spring-boot:run
```

### Oracle Database (19c / 23ai AI Vector Search)
```bash
export SPRING_PROFILES_ACTIVE=oracle
export DB_URL=jdbc:oracle:thin:@//your-oracle-host:1521/ORCLPDB1
export DB_USERNAME=workbench_app
export DB_PASSWORD=your_secret
cd backend && mvn spring-boot:run
```

See `docs/DATABASE_PORTABILITY.md` and `backend/src/main/resources/db/` for full DDL scripts.

---

## Repository Structure

```text
enterprise-ai-agent-workbench/
├── backend/
│   ├── src/main/java/...        # Spring Boot Controllers, Multi-Agent Engine, Embedded RAG
│   └── src/main/resources/
│       ├── static/              # Workbench UI (index.html + app.js — zero Vite/Node)
│       ├── application*.yml     # Profiles: h2 (default), postgres, oracle
│       └── db/                  # Portable DDL scripts for H2, PostgreSQL, and Oracle
├── skills/                      # Org-baseline skill.md files organized by tech stack
├── docs/                        # Enterprise Architecture & Database Portability guides
├── scripts/                     # One-command start scripts (macOS/Linux & Windows)
└── .github/workflows/ci.yml     # GitHub Actions Maven CI pipeline
```

---

## Pushing to GitHub

```bash
git init
git add .
git commit -m "Initial commit: Enterprise AI Agent Workbench (Pure Spring Boot)"
git branch -M main
git remote add origin <your-private-enterprise-repo-url>
git push -u origin main
```
