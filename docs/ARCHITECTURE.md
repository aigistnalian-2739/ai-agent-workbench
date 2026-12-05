# Enterprise AI Agent Workbench — System Architecture
> **CONFIDENTIAL — INTERNAL USE ONLY**

## 1. Five-Plane Architecture

1. **Presentation Plane (React + Vite + Tailwind):**
   - Top Bar: Stack switcher (`Java`, `Python`, `IBM Mainframe`, `Cloud`) + SSO/User Profile & Settings.
   - Left Rail: Dynamically filtered Agents (Supervisors/Specialists) and `skill.md` files.
   - Center Workspace: Resizable/toggleable **Skill Editor** (`skill.md` customization, diff vs baseline, reset) and **Live Chat** with collapsible **Sub-Agent Execution Traces**.
2. **Control & Registry Plane (Spring Boot):**
   - 3-tier skill resolution (`ORG` baseline -> `TEAM` override -> `USER` personal fork).
   - Automatic loading of org-approved `skills/<stack>/*.md` files on startup (GitOps-ready).
3. **Agent Orchestration Plane:**
   - Supervisor agent evaluates user prompt, queries the **Embedded RAG** index for stack-specific guidelines, delegates tasks to declared `sub_agents`, enforces a `max_turns` circuit breaker, and synthesizes the final response.
4. **Tool & MCP Fabric (Extensible):**
   - `skill.md` YAML frontmatter declares allowed MCP tools (e.g., `mcp://internal-git-readonly`, `mcp://jira-lookup`).
5. **Governance & LLM Gateway Plane:**
   - Configurable `LlmClientService` supporting OpenAI, Gemini, or corporate LLM gateways (LiteLLM / Azure APIM) via base-URL override.
   - Non-editable stack-level system guardrails injected above user `skill.md` forks.

## 2. Multi-Agent Execution Flow

```text
User Prompt -> Resolve Effective skill.md (Org + User Fork)
            -> Retrieve Top-K Stack Knowledge Chunks (Embedded RAG / pgvector / Oracle 23ai)
            -> Supervisor Agent Planning
               ├─> Sub-Agent 1 (e.g., Code Auditor / COBOL Parser)
               └─> Sub-Agent 2 (e.g., JUnit 5 Generator / Spring Architect)
            -> Supervisor Synthesis + Execution Trace Persistence
            -> UI Renders Answer + Collapsible Trace Tree
```
