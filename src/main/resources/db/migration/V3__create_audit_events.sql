
-- BIGSERIAL is increment as PostgreSQL automaticlt generates ID
-- username is account involved in login attempt
-- event_type is event like login success, failure, locked or disabled
CREATE TABLE audit_events (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50),
    event_type VARCHAR(50) NOT NULL,
    ip VARCHAR(45),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- optimization for finding records faster
CREATE INDEX idx_audit_events_username ON audit_events(username);
CREATE INDEX idx_audit_events_created_at ON audit_events(created_at);

