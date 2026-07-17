-- Event Store Database Initialization
-- Used by Axon Framework for event sourcing

-- Axon Framework tables
CREATE TABLE IF NOT EXISTS token_entry (
    segment INT NOT NULL,
    owner VARCHAR(255),
    last_stored_timestamp TIMESTAMP NOT NULL,
    token BYTEA,
    token_type VARCHAR(255),
    processor_name VARCHAR(255) NOT NULL,
    PRIMARY KEY (processor_name, segment)
);

CREATE TABLE IF NOT EXISTS saga_entry (
    saga_id VARCHAR(255) NOT NULL,
    revision VARCHAR(255),
    saga_type VARCHAR(255),
    serialized_state BYTEA,
    PRIMARY KEY (saga_id)
);

CREATE TABLE IF NOT EXISTS association_value_entry (
    id BIGSERIAL NOT NULL,
    association_key VARCHAR(255) NOT NULL,
    association_value VARCHAR(255),
    saga_id VARCHAR(255) NOT NULL,
    saga_type VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_association_value 
    ON association_value_entry (saga_type, association_key, association_value);

-- Event tracking
CREATE TABLE IF NOT EXISTS domain_event_entry (
    global_index BIGSERIAL NOT NULL,
    event_id VARCHAR(255) NOT NULL,
    aggregate_identifier VARCHAR(255) NOT NULL,
    sequence_number BIGINT NOT NULL,
    payload_revision VARCHAR(255),
    payload_type VARCHAR(255) NOT NULL,
    time_stamp VARCHAR(255) NOT NULL,
    event_identifier VARCHAR(255) NOT NULL,
    payload BYTEA NOT NULL,
    metadata BYTEA,
    PRIMARY KEY (global_index)
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_domain_event 
    ON domain_event_entry (aggregate_identifier, sequence_number);

CREATE INDEX IF NOT EXISTS idx_domain_event_type 
    ON domain_event_entry (payload_type);

-- Snapshot tracking
CREATE TABLE IF NOT EXISTS snapshot_event_entry (
    sequence_number BIGINT NOT NULL,
    aggregate_identifier VARCHAR(255) NOT NULL,
    event_identifier VARCHAR(255) NOT NULL,
    metadata BYTEA,
    payload BYTEA NOT NULL,
    payload_revision VARCHAR(255),
    payload_type VARCHAR(255) NOT NULL,
    time_stamp VARCHAR(255) NOT NULL,
    PRIMARY KEY (aggregate_identifier, sequence_number)
);

-- Dead letter queue for failed events
CREATE TABLE IF NOT EXISTS dead_letter_entry (
    id BIGSERIAL NOT NULL,
    diagnostic_context TEXT,
    cause_message VARCHAR(512),
    cause_stacktrace TEXT,
    event BYTEA NOT NULL,
    exception_class VARCHAR(512),
    message_id VARCHAR(255) NOT NULL,
    processing_result VARCHAR(255),
    processing_start_date TIMESTAMP NOT NULL,
    processing_start_token BIGINT,
    processor_name VARCHAR(255) NOT NULL,
    sequence_number BIGINT,
    time_stamp VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
);

-- Indexes for performance
CREATE INDEX IF NOT EXISTS idx_domain_event_aggregate 
    ON domain_event_entry (aggregate_identifier);

CREATE INDEX IF NOT EXISTS idx_domain_event_timestamp 
    ON domain_event_entry (time_stamp);

CREATE INDEX IF NOT EXISTS idx_dead_letter_processor 
    ON dead_letter_entry (processor_name);

-- Comments
COMMENT ON TABLE token_entry IS 'Axon tracking token positions';
COMMENT ON TABLE saga_entry IS 'Axon saga instance states';
COMMENT ON TABLE association_value_entry IS 'Axon saga associations';
COMMENT ON TABLE domain_event_entry IS 'Domain events for event sourcing';
COMMENT ON TABLE snapshot_event_entry IS 'Aggregate snapshots for performance';
COMMENT ON TABLE dead_letter_entry IS 'Failed events requiring manual intervention';
