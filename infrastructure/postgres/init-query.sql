-- Query Database Initialization
-- Used for CQRS read models

-- Account summary table (read model)
CREATE TABLE IF NOT EXISTS account_summary (
    id UUID PRIMARY KEY,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    owner_id VARCHAR(255) NOT NULL,
    balance DECIMAL(19,4) NOT NULL DEFAULT 0.00,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_account_owner ON account_summary(owner_id);
CREATE INDEX idx_account_status ON account_summary(status);
CREATE INDEX idx_account_number ON account_summary(account_number);

-- Transaction history table (read model)
CREATE TABLE IF NOT EXISTS transaction_history (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL REFERENCES account_summary(id),
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(19,4) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    description TEXT,
    counterparty_account_id UUID,
    status VARCHAR(20) NOT NULL,
    reference_id VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    metadata JSONB
);

CREATE INDEX idx_transaction_account ON transaction_history(account_id);
CREATE INDEX idx_transaction_date ON transaction_history(created_at);
CREATE INDEX idx_transaction_type ON transaction_history(transaction_type);
CREATE INDEX idx_transaction_status ON transaction_history(status);

-- Payment summary table (read model)
CREATE TABLE IF NOT EXISTS payment_summary (
    id UUID PRIMARY KEY,
    from_account_id UUID NOT NULL REFERENCES account_summary(id),
    to_account_id UUID NOT NULL REFERENCES account_summary(id),
    amount DECIMAL(19,4) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(20) NOT NULL,
    description TEXT,
    reference_id VARCHAR(255),
    initiated_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP,
    failed_at TIMESTAMP,
    failure_reason TEXT,
    metadata JSONB
);

CREATE INDEX idx_payment_from ON payment_summary(from_account_id);
CREATE INDEX idx_payment_to ON payment_summary(to_account_id);
CREATE INDEX idx_payment_status ON payment_summary(status);
CREATE INDEX idx_payment_date ON payment_summary(initiated_at);

-- Fraud detection results (read model)
CREATE TABLE IF NOT EXISTS fraud_analysis (
    id UUID PRIMARY KEY,
    transaction_id UUID NOT NULL,
    account_id UUID NOT NULL,
    fraud_score DECIMAL(5,2) NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    rule_results JSONB,
    anomaly_score JSONB,
    velocity_check JSONB,
    geo_location_risk JSONB,
    analyzed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    action_taken VARCHAR(50),
    reviewed_by VARCHAR(255),
    reviewed_at TIMESTAMP
);

CREATE INDEX idx_fraud_account ON fraud_analysis(account_id);
CREATE INDEX idx_fraud_risk ON fraud_analysis(risk_level);
CREATE INDEX idx_fraud_date ON fraud_analysis(analyzed_at);

-- Notification log (read model)
CREATE TABLE IF NOT EXISTS notification_log (
    id UUID PRIMARY KEY,
    recipient_id VARCHAR(255) NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    subject VARCHAR(255),
    message TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    sent_at TIMESTAMP,
    delivered_at TIMESTAMP,
    failed_at TIMESTAMP,
    error_message TEXT,
    metadata JSONB
);

CREATE INDEX idx_notification_recipient ON notification_log(recipient_id);
CREATE INDEX idx_notification_type ON notification_log(notification_type);
CREATE INDEX idx_notification_date ON notification_log(sent_at);

-- Audit summary (read model)
CREATE TABLE IF NOT EXISTS audit_summary (
    id UUID PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL,
    entity_id VARCHAR(255) NOT NULL,
    action VARCHAR(50) NOT NULL,
    performed_by VARCHAR(255) NOT NULL,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    changes JSONB,
    ip_address VARCHAR(45),
    user_agent TEXT
);

CREATE INDEX idx_audit_entity ON audit_summary(entity_type, entity_id);
CREATE INDEX idx_audit_user ON audit_summary(performed_by);
CREATE INDEX idx_audit_date ON audit_summary(timestamp);

-- Materialized view for account balance history
CREATE MATERIALIZED VIEW IF NOT EXISTS account_balance_history AS
SELECT 
    account_id,
    DATE(created_at) as transaction_date,
    SUM(CASE WHEN transaction_type = 'DEPOSIT' THEN amount ELSE 0 END) as total_deposits,
    SUM(CASE WHEN transaction_type = 'WITHDRAWAL' THEN amount ELSE 0 END) as total_withdrawals,
    SUM(CASE WHEN transaction_type = 'TRANSFER' AND counterparty_account_id IS NOT NULL THEN amount ELSE 0 END) as total_transfers,
    COUNT(*) as transaction_count
FROM transaction_history
GROUP BY account_id, DATE(created_at)
WITH DATA;

CREATE UNIQUE INDEX idx_balance_history 
    ON account_balance_history(account_id, transaction_date);

-- Functions for updated_at trigger
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Apply triggers
CREATE TRIGGER update_account_summary_updated_at 
    BEFORE UPDATE ON account_summary
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

-- Comments
COMMENT ON TABLE account_summary IS 'Denormalized account data for fast reads';
COMMENT ON TABLE transaction_history IS 'Complete transaction history for queries';
COMMENT ON TABLE payment_summary IS 'Payment processing status tracking';
COMMENT ON TABLE fraud_analysis IS 'Fraud detection results and risk scores';
COMMENT ON TABLE notification_log IS 'All notifications sent to users';
COMMENT ON TABLE audit_summary IS 'Simplified audit trail for reporting';
