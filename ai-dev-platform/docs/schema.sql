-- AI Dev Platform - Database Schema (PostgreSQL)

CREATE TABLE IF NOT EXISTS t_project (
    id              BIGINT PRIMARY KEY,
    name            VARCHAR(200) NOT NULL,
    description     TEXT,
    git_repo_url    VARCHAR(500),
    default_branch  VARCHAR(100) DEFAULT 'main',
    tech_stack      VARCHAR(500),
    status          VARCHAR(50) DEFAULT 'active',
    owner_id        BIGINT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by      VARCHAR(100),
    deleted         INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_requirement (
    id                      BIGINT PRIMARY KEY,
    project_id              BIGINT NOT NULL,
    title                   VARCHAR(200),
    business_background     TEXT NOT NULL,
    user_type               VARCHAR(200),
    function_description    TEXT NOT NULL,
    priority                VARCHAR(50) DEFAULT 'medium',
    status                  VARCHAR(50) DEFAULT 'pending',
    created_at              TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at              TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by              VARCHAR(100),
    deleted                 INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_prd_document (
    id                  BIGINT PRIMARY KEY,
    requirement_id      BIGINT NOT NULL,
    project_id          BIGINT NOT NULL,
    product_background  TEXT,
    user_stories        TEXT,
    feature_list        TEXT,
    page_prototype      TEXT,
    api_design          TEXT,
    data_structure      TEXT,
    version             VARCHAR(50),
    status              VARCHAR(50),
    raw_content         TEXT,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by          VARCHAR(100),
    deleted             INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_tech_design (
    id                  BIGINT PRIMARY KEY,
    prd_id              BIGINT,
    project_id          BIGINT NOT NULL,
    system_architecture TEXT,
    database_design     TEXT,
    api_interface       TEXT,
    tech_selection      TEXT,
    sequence_diagram    TEXT,
    version             VARCHAR(50),
    status              VARCHAR(50),
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by          VARCHAR(100),
    deleted             INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_pipeline (
    id              BIGINT PRIMARY KEY,
    project_id      BIGINT NOT NULL,
    requirement_id  BIGINT,
    current_phase   VARCHAR(50),
    status          VARCHAR(50),
    trigger_type    VARCHAR(50),
    started_at      TIMESTAMP,
    completed_at    TIMESTAMP,
    execution_log   TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by      VARCHAR(100),
    deleted         INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_agent_task (
    id              BIGINT PRIMARY KEY,
    project_id      BIGINT NOT NULL,
    requirement_id  BIGINT,
    pipeline_id     VARCHAR(100),
    agent_type      VARCHAR(50) NOT NULL,
    phase           VARCHAR(50),
    status          VARCHAR(50),
    input_payload   TEXT,
    output_payload  TEXT,
    error_message   TEXT,
    retry_count     INT DEFAULT 0,
    max_retries     INT DEFAULT 3,
    started_at      TIMESTAMP,
    completed_at    TIMESTAMP,
    parent_task_id  BIGINT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by      VARCHAR(100),
    deleted         INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_code_generation (
    id              BIGINT PRIMARY KEY,
    project_id      BIGINT NOT NULL,
    task_id         BIGINT,
    tech_design_id  BIGINT,
    file_path       VARCHAR(500),
    language        VARCHAR(50),
    generated_code  TEXT,
    diff_patch      TEXT,
    branch          VARCHAR(200),
    commit_hash     VARCHAR(100),
    pull_request_url VARCHAR(500),
    status          VARCHAR(50),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by      VARCHAR(100),
    deleted         INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_code_review_record (
    id                  BIGINT PRIMARY KEY,
    project_id          BIGINT NOT NULL,
    code_generation_id  BIGINT,
    review_type         VARCHAR(50),
    severity            VARCHAR(50),
    file_path           VARCHAR(500),
    line_number         INT,
    issue_description   TEXT,
    suggestion          TEXT,
    fixed_code          TEXT,
    auto_fixed          BOOLEAN DEFAULT FALSE,
    status              VARCHAR(50),
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by          VARCHAR(100),
    deleted             INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_test_record (
    id              BIGINT PRIMARY KEY,
    project_id      BIGINT NOT NULL,
    task_id         BIGINT,
    test_type       VARCHAR(100),
    test_code       TEXT,
    test_result     TEXT,
    total_cases     INT,
    passed_cases    INT,
    failed_cases    INT,
    coverage_rate   DECIMAL(5,2),
    status          VARCHAR(50),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by      VARCHAR(100),
    deleted         INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_deployment_record (
    id              BIGINT PRIMARY KEY,
    project_id      BIGINT NOT NULL,
    task_id         BIGINT,
    environment     VARCHAR(50),
    branch          VARCHAR(200),
    commit_hash     VARCHAR(100),
    docker_image    VARCHAR(500),
    k8s_namespace   VARCHAR(100),
    pipeline_url    VARCHAR(500),
    status          VARCHAR(50),
    deployed_at     TIMESTAMP,
    rollback_version VARCHAR(100),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by      VARCHAR(100),
    deleted         INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_knowledge_document (
    id          BIGINT PRIMARY KEY,
    category    VARCHAR(100),
    title       VARCHAR(300),
    content     TEXT,
    source      VARCHAR(500),
    vector_id   VARCHAR(200),
    indexed     BOOLEAN DEFAULT FALSE,
    tags        VARCHAR(500),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by  VARCHAR(100),
    deleted     INT DEFAULT 0
);

-- Indexes
CREATE INDEX idx_requirement_project ON t_requirement(project_id);
CREATE INDEX idx_prd_requirement ON t_prd_document(requirement_id);
CREATE INDEX idx_pipeline_project ON t_pipeline(project_id);
CREATE INDEX idx_agent_task_pipeline ON t_agent_task(pipeline_id);
CREATE INDEX idx_agent_task_project ON t_agent_task(project_id);
CREATE INDEX idx_code_gen_project ON t_code_generation(project_id);
CREATE INDEX idx_review_project ON t_code_review_record(project_id);
CREATE INDEX idx_test_project ON t_test_record(project_id);
CREATE INDEX idx_deploy_project ON t_deployment_record(project_id);
CREATE INDEX idx_knowledge_category ON t_knowledge_document(category);
