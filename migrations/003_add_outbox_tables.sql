--liquibase formatted sql

--changeset maria:3
CREATE TYPE outbox_status AS ENUM ('PENDING', 'PUBLISHED', 'FAILED', 'SKIPPED');
CREATE TABLE outbox (
                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        event_id VARCHAR(255) UNIQUE NOT NULL,
                        aggregate_id BIGINT NOT NULL,
                        event_type VARCHAR(100) NOT NULL,
                        payload TEXT NOT NULL,
                        status outbox_status NOT NULL DEFAULT 'PENDING',
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        processed_at TIMESTAMP,
                        retry_count INT NOT NULL DEFAULT 0,
                        last_error TEXT,
                        kafka_partition INT,
                        kafka_offset BIGINT
);

CREATE INDEX idx_outbox_status_created ON outbox(status, created_at);
CREATE INDEX idx_outbox_aggregate_id ON outbox(aggregate_id);
CREATE INDEX idx_outbox_event_type ON outbox(event_type);

--changeset maria:4

CREATE TABLE failed_outbox (
                               id UUID PRIMARY KEY,
                               event_id VARCHAR(255) NOT NULL,
                               aggregate_id BIGINT NOT NULL,
                               event_type VARCHAR(100) NOT NULL,
                               payload TEXT NOT NULL,
                               status outbox_status NOT NULL,
                               created_at TIMESTAMP NOT NULL,
                               failed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               retry_count INT NOT NULL,
                               last_error TEXT NOT NULL,
                               failure_reason VARCHAR(255)
);

CREATE INDEX idx_failed_outbox_failed_at ON failed_outbox(failed_at);

--changeset maria:5

CREATE OR REPLACE FUNCTION update_outbox_processed_at()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.status = 'PUBLISHED' AND OLD.status != 'PUBLISHED' THEN
        NEW.processed_at = CURRENT_TIMESTAMP;
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_outbox_processed_at
    BEFORE UPDATE ON outbox
    FOR EACH ROW
    EXECUTE FUNCTION update_outbox_processed_at();
