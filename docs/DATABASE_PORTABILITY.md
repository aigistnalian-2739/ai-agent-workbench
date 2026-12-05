# Database & RAG Portability Guide
> **CONFIDENTIAL — INTERNAL USE ONLY**

The Enterprise AI Agent Workbench is engineered to run with **zero external infrastructure** during demos and prototypes, while scaling cleanly to enterprise **Oracle** or **PostgreSQL** databases in production.

## Supported Modes

| Mode | Spring Profile | Relational DB | RAG / Vector Store | Setup Required |
| :--- | :--- | :--- | :--- | :--- |
| **Demo / Local** | `h2` *(default)* | Embedded H2 (in-memory or file) | Embedded Local RAG (TF-IDF / Cosine in JVM + H2 chunks) | **None** (API key only) |
| **Enterprise Postgres** | `postgres` | PostgreSQL 15+ | `pgvector` extension (`VECTOR(1536)`) | Postgres JDBC URL & credentials |
| **Enterprise Oracle** | `oracle` | Oracle Database 19c / 23ai | Oracle 23ai `VECTOR` column (or CLOB fallback on 19c) | Oracle JDBC URL & credentials |

## Switching Profiles

1. **Relational Layer:** All JPA entities use standard ANSI SQL types (`VARCHAR`, `CLOB`/`TEXT`, `TIMESTAMP`) without vendor-locked annotations. Reference DDL scripts are provided in `backend/src/main/resources/db/`:
   - `schema-h2.sql`
   - `schema-postgres.sql`
   - `schema-oracle.sql`
2. **RAG Layer:** `EmbeddedRagService` is a clean Spring service bean. For production scale, add a `PgVectorRagService` or `OracleVectorRagService` bean annotated with `@Profile("postgres")` / `@Profile("oracle")` without changing a single line in `MultiAgentOrchestrator`.
