CREATE TABLE projects (
 id BIGSERIAL PRIMARY KEY, name VARCHAR(120) NOT NULL, project_key VARCHAR(30) NOT NULL UNIQUE,
 description VARCHAR(1000), status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', owner_email VARCHAR(254) NOT NULL,
 created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE sprints (
 id BIGSERIAL PRIMARY KEY, project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
 name VARCHAR(100) NOT NULL, goal VARCHAR(1000), start_date DATE NOT NULL, end_date DATE NOT NULL,
 status VARCHAR(20) NOT NULL DEFAULT 'PLANNED', CONSTRAINT uk_sprint_project_name UNIQUE(project_id,name),
 CONSTRAINT ck_sprint_dates CHECK(end_date >= start_date)
);
CREATE TABLE tasks (
 id BIGSERIAL PRIMARY KEY, project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
 sprint_id BIGINT REFERENCES sprints(id) ON DELETE SET NULL, title VARCHAR(180) NOT NULL, description VARCHAR(2000),
 type VARCHAR(20) NOT NULL DEFAULT 'TASK', status VARCHAR(20) NOT NULL DEFAULT 'TODO',
 priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM', assignee_email VARCHAR(254), due_date DATE,
 story_points INTEGER NOT NULL DEFAULT 0 CHECK(story_points BETWEEN 0 AND 100)
);
CREATE INDEX idx_sprints_project ON sprints(project_id);
CREATE INDEX idx_tasks_project_status ON tasks(project_id,status);
CREATE INDEX idx_tasks_sprint ON tasks(sprint_id);
