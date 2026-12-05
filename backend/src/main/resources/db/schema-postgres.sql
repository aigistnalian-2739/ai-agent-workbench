-- Enterprise PostgreSQL + pgvector Production DDL
-- Prerequisite: CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS tech_stacks (
    id              VARCHAR(64) PRIMARY KEY,
    slug            VARCHAR(50) UNIQUE NOT NULL,
    display_name    VARCHAR(100) NOT NULL,
    description     VARCHAR(500),
    system_preamble TEXT NOT NULL,
    active          BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS user_profiles (
    id                  VARCHAR(64) PRIMARY KEY,
    email               VARCHAR(150) UNIQUE NOT NULL,
    display_name        VARCHAR(150) NOT NULL,
    department          VARCHAR(100),
    role_title          VARCHAR(100),
    default_stack_slug  VARCHAR(50) NOT NULL,
    preferred_provider  VARCHAR(30) DEFAULT 'demo',
    preferred_model     VARCHAR(100) DEFAULT 'gpt-4o-mini'
);

CREATE TABLE IF NOT EXISTS skills (
    id               VARCHAR(64) PRIMARY KEY,
    stack_slug       VARCHAR(50) NOT NULL,
    slug             VARCHAR(100) NOT NULL,
    name             VARCHAR(150) NOT NULL,
    scope            VARCHAR(20) NOT NULL,
    owner_user_id    VARCHAR(64),
    parent_skill_id  VARCHAR(64),
    agent_role       VARCHAR(30) NOT NULL,
    sub_agent_slugs  VARCHAR(500),
    allowed_tools    VARCHAR(500),
    markdown_content TEXT NOT NULL,
    version          INT NOT NULL DEFAULT 1,
    updated_at       TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS knowledge_chunks (
    id          VARCHAR(64) PRIMARY KEY,
    stack_slug  VARCHAR(50) NOT NULL,
    title       VARCHAR(200) NOT NULL,
    content     TEXT NOT NULL,
    source_ref  VARCHAR(255)
    -- For production pgvector: embedding VECTOR(1536)
);
