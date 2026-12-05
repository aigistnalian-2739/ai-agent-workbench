-- Enterprise Oracle Database (19c / 23ai) Production DDL
-- Note: On Oracle 23ai, add `embedding VECTOR(1536, FLOAT32)` to knowledge_chunks.

CREATE TABLE tech_stacks (
    id              VARCHAR2(64) PRIMARY KEY,
    slug            VARCHAR2(50) UNIQUE NOT NULL,
    display_name    VARCHAR2(100) NOT NULL,
    description     VARCHAR2(500),
    system_preamble CLOB NOT NULL,
    active          NUMBER(1) DEFAULT 1
);

CREATE TABLE user_profiles (
    id                  VARCHAR2(64) PRIMARY KEY,
    email               VARCHAR2(150) UNIQUE NOT NULL,
    display_name        VARCHAR2(150) NOT NULL,
    department          VARCHAR2(100),
    role_title          VARCHAR2(100),
    default_stack_slug  VARCHAR2(50) NOT NULL,
    preferred_provider  VARCHAR2(30) DEFAULT 'demo',
    preferred_model     VARCHAR2(100) DEFAULT 'gpt-4o-mini'
);

CREATE TABLE skills (
    id               VARCHAR2(64) PRIMARY KEY,
    stack_slug       VARCHAR2(50) NOT NULL,
    slug             VARCHAR2(100) NOT NULL,
    name             VARCHAR2(150) NOT NULL,
    scope            VARCHAR2(20) NOT NULL,
    owner_user_id    VARCHAR2(64),
    parent_skill_id  VARCHAR2(64),
    agent_role       VARCHAR2(30) NOT NULL,
    sub_agent_slugs  VARCHAR2(500),
    allowed_tools    VARCHAR2(500),
    markdown_content CLOB NOT NULL,
    version          NUMBER(10) DEFAULT 1 NOT NULL,
    updated_at       TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP
);

CREATE TABLE knowledge_chunks (
    id          VARCHAR2(64) PRIMARY KEY,
    stack_slug  VARCHAR2(50) NOT NULL,
    title       VARCHAR2(200) NOT NULL,
    content     CLOB NOT NULL,
    source_ref  VARCHAR2(255)
);
