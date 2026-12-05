-- Reference H2 DDL (Auto-managed by JPA in h2 profile)
CREATE TABLE IF NOT EXISTS tech_stacks (
    id VARCHAR(64) PRIMARY KEY,
    slug VARCHAR(50) UNIQUE NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    system_preamble CLOB NOT NULL,
    active BOOLEAN DEFAULT TRUE
);
