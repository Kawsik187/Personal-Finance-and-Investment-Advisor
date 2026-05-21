-- =====================================================
-- PERSONAL FINANCE & AI INVESTMENT ADVISOR PLATFORM
-- COMPLETE DATABASE SCHEMA (PostgreSQL)
-- Version: 1.0
-- =====================================================
-- =====================================================
-- CONTINUE: AI/ML MODELS & FRAUD DETECTION
-- =====================================================
CREATE TABLE fraud_detection_logs (
    log_id BIGSERIAL PRIMARY KEY,
    transaction_id BIGINT REFERENCES transactions(transaction_id),
    user_id BIGINT REFERENCES users(user_id),
    fraud_score DECIMAL(5, 2),
    risk_level VARCHAR(20),
    -- low, medium, high, critical
    fraud_indicators TEXT [],
    model_version VARCHAR(20),
    is_flagged BOOLEAN DEFAULT FALSE,
    is_reviewed BOOLEAN DEFAULT FALSE,
    admin_notes TEXT,
    detected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE risk_profiles (
    profile_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    assessment_date DATE NOT NULL,
    risk_score INTEGER CHECK (
        risk_score >= 0
        AND risk_score <= 100
    ),
    risk_category VARCHAR(20),
    -- conservative, moderate, aggressive
    investment_horizon_years INTEGER,
    monthly_income_stability DECIMAL(5, 2),
    emergency_fund_months DECIMAL(3, 1),
    debt_to_income_ratio DECIMAL(5, 2),
    investment_knowledge_level INTEGER CHECK (
        investment_knowledge_level >= 1
        AND investment_knowledge_level <= 5
    ),
    questionnaire_responses JSONB,
    recommended_asset_allocation JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE spending_patterns (
    pattern_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    analysis_period VARCHAR(20),
    -- monthly, quarterly, yearly
    start_date DATE,
    end_date DATE,
    spending_personality VARCHAR(50),
    -- saver, moderate_spender, spender, emotional_spender
    average_monthly_expense DECIMAL(15, 2),
    expense_volatility DECIMAL(5, 2),
    top_categories JSONB,
    spending_by_time_of_day JSONB,
    spending_by_day_of_week JSONB,
    impulse_purchase_rate DECIMAL(5, 2),
    recommendations TEXT [],
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE cashflow_forecasts (
    forecast_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    forecast_date DATE NOT NULL,
    forecast_horizon_days INTEGER,
    predicted_balance DECIMAL(15, 2),
    confidence_interval_lower DECIMAL(15, 2),
    confidence_interval_upper DECIMAL(15, 2),
    predicted_income DECIMAL(15, 2),
    predicted_expenses DECIMAL(15, 2),
    minimum_balance_date DATE,
    minimum_balance_amount DECIMAL(15, 2),
    overdraft_risk_score DECIMAL(5, 2),
    model_version VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- ALERTS & NOTIFICATIONS
-- =====================================================
CREATE TABLE notifications (
    notification_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    notification_type VARCHAR(50),
    -- budget_alert, bill_reminder, goal_milestone, investment_alert, security_alert
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    priority VARCHAR(20) DEFAULT 'medium',
    -- low, medium, high, urgent
    category VARCHAR(100),
    related_entity_type VARCHAR(50),
    -- transaction, budget, goal, investment
    related_entity_id BIGINT,
    action_url VARCHAR(500),
    is_read BOOLEAN DEFAULT FALSE,
    is_sent BOOLEAN DEFAULT FALSE,
    delivery_channels TEXT [],
    -- push, email, sms, in_app
    scheduled_for TIMESTAMP,
    sent_at TIMESTAMP,
    read_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_notifications_user_unread ON notifications(user_id, is_read);
CREATE INDEX idx_notifications_priority ON notifications(user_id, priority, created_at DESC);
CREATE TABLE user_preferences (
    preference_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    notification_preferences JSONB,
    dashboard_layout JSONB,
    theme VARCHAR(20) DEFAULT 'light',
    language VARCHAR(10) DEFAULT 'en',
    date_format VARCHAR(20) DEFAULT 'DD/MM/YYYY',
    number_format VARCHAR(20) DEFAULT 'indian',
    budget_alert_threshold INTEGER DEFAULT 80,
    email_notifications_enabled BOOLEAN DEFAULT TRUE,
    push_notifications_enabled BOOLEAN DEFAULT TRUE,
    sms_notifications_enabled BOOLEAN DEFAULT FALSE,
    marketing_emails_enabled BOOLEAN DEFAULT FALSE,
    data_sharing_consent BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- DOCUMENT & RECEIPT MANAGEMENT
-- =====================================================
CREATE TABLE documents (
    document_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    document_type VARCHAR(50),
    -- receipt, invoice, tax_document, statement, policy, other
    document_name VARCHAR(255) NOT NULL,
    file_name VARCHAR(255),
    file_size_kb INTEGER,
    mime_type VARCHAR(100),
    storage_url VARCHAR(500) NOT NULL,
    related_entity_type VARCHAR(50),
    -- transaction, investment, insurance, tax
    related_entity_id BIGINT,
    upload_date DATE DEFAULT CURRENT_DATE,
    expiry_date DATE,
    tags TEXT [],
    ocr_text TEXT,
    extracted_data JSONB,
    is_verified BOOLEAN DEFAULT FALSE,
    is_archived BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_documents_user_type ON documents(user_id, document_type);
CREATE TABLE tax_documents (
    tax_doc_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    financial_year VARCHAR(10) NOT NULL,
    -- '2024-25'
    document_type VARCHAR(50),
    -- form16, itr, tds_certificate, 80c_proof, capital_gains
    document_id BIGINT REFERENCES documents(document_id),
    amount DECIMAL(15, 2),
    tax_section VARCHAR(20),
    -- 80C, 80D, 80G, etc.
    filing_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- REPORTS & ANALYTICS
-- =====================================================
CREATE TABLE saved_reports (
    report_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    report_name VARCHAR(255) NOT NULL,
    report_type VARCHAR(50),
    -- net_worth, expense_analysis, investment_performance, tax_summary, custom
    report_parameters JSONB,
    report_filters JSONB,
    report_format VARCHAR(20),
    -- pdf, excel, csv
    schedule_enabled BOOLEAN DEFAULT FALSE,
    schedule_frequency VARCHAR(20),
    -- daily, weekly, monthly, quarterly
    last_generated_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE report_history (
    history_id BIGSERIAL PRIMARY KEY,
    report_id BIGINT REFERENCES saved_reports(report_id) ON DELETE CASCADE,
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    file_url VARCHAR(500),
    file_size_kb INTEGER,
    generation_time_ms INTEGER
);
-- =====================================================
-- INTEGRATIONS & EXTERNAL SERVICES
-- =====================================================
CREATE TABLE api_integrations (
    integration_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    service_name VARCHAR(100) NOT NULL,
    -- plaid, yodlee, zerodha, groww, etc.
    service_type VARCHAR(50),
    -- bank_aggregator, broker, crypto_exchange, payment_gateway
    api_key_encrypted TEXT,
    api_secret_encrypted TEXT,
    access_token_encrypted TEXT,
    refresh_token_encrypted TEXT,
    integration_status VARCHAR(20) DEFAULT 'active',
    last_synced_at TIMESTAMP,
    sync_frequency_minutes INTEGER DEFAULT 60,
    auto_sync_enabled BOOLEAN DEFAULT TRUE,
    error_count INTEGER DEFAULT 0,
    last_error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE sync_logs (
    sync_log_id BIGSERIAL PRIMARY KEY,
    integration_id BIGINT REFERENCES api_integrations(integration_id) ON DELETE CASCADE,
    sync_started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    sync_completed_at TIMESTAMP,
    sync_status VARCHAR(20),
    -- success, failed, partial
    records_synced INTEGER DEFAULT 0,
    records_failed INTEGER DEFAULT 0,
    error_details TEXT,
    sync_duration_ms INTEGER
);
-- =====================================================
-- GAMIFICATION & ACHIEVEMENTS
-- =====================================================
CREATE TABLE achievements (
    achievement_id BIGSERIAL PRIMARY KEY,
    achievement_name VARCHAR(255) NOT NULL,
    achievement_type VARCHAR(50),
    -- savings_milestone, investment_milestone, budget_streak, goal_achieved
    description TEXT,
    icon VARCHAR(100),
    criteria JSONB,
    reward_points INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE user_achievements (
    user_achievement_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    achievement_id BIGINT REFERENCES achievements(achievement_id),
    achieved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    achievement_data JSONB,
    is_notified BOOLEAN DEFAULT FALSE,
    UNIQUE(user_id, achievement_id)
);
CREATE TABLE user_points (
    point_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    points_earned INTEGER NOT NULL,
    points_type VARCHAR(50),
    -- budget_maintained, goal_achieved, investment_made, streak_maintained
    reason TEXT,
    earned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- FINANCIAL CALCULATORS & TOOLS
-- =====================================================
CREATE TABLE calculator_sessions (
    session_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id),
    calculator_type VARCHAR(50),
    -- retirement, sip, emi, tax, compound_interest
    input_parameters JSONB NOT NULL,
    output_results JSONB NOT NULL,
    is_saved BOOLEAN DEFAULT FALSE,
    session_name VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- AUDIT & COMPLIANCE
-- =====================================================
CREATE TABLE audit_logs (
    audit_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id),
    action_type VARCHAR(50),
    -- create, update, delete, login, logout, export
    entity_type VARCHAR(50),
    -- transaction, budget, investment, user_profile
    entity_id BIGINT,
    old_values JSONB,
    new_values JSONB,
    ip_address INET,
    user_agent TEXT,
    session_id VARCHAR(255),
    action_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_audit_logs_user ON audit_logs(user_id, action_timestamp DESC);
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE TABLE data_export_requests (
    export_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    export_type VARCHAR(50),
    -- full_data, transactions, investments, documents
    export_format VARCHAR(20),
    -- json, csv, pdf
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processing_status VARCHAR(20) DEFAULT 'pending',
    -- pending, processing, completed, failed
    file_url VARCHAR(500),
    file_size_kb INTEGER,
    expires_at TIMESTAMP,
    completed_at TIMESTAMP
);
-- =====================================================
-- AI CHATBOT & SUPPORT
-- =====================================================
CREATE TABLE chat_conversations (
    conversation_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    conversation_type VARCHAR(50),
    -- financial_advice, support, general
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ended_at TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    satisfaction_rating INTEGER CHECK (
        satisfaction_rating >= 1
        AND satisfaction_rating <= 5
    ),
    tags TEXT []
);
CREATE TABLE chat_messages (
    message_id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT REFERENCES chat_conversations(conversation_id) ON DELETE CASCADE,
    sender_type VARCHAR(20),
    -- user, ai, support_agent
    message_text TEXT NOT NULL,
    message_metadata JSONB,
    intent VARCHAR(100),
    confidence_score DECIMAL(5, 2),
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE voice_commands (
    command_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    audio_url VARCHAR(500),
    transcribed_text TEXT,
    interpreted_intent VARCHAR(100),
    command_response TEXT,
    execution_status VARCHAR(20),
    -- success, failed, clarification_needed
    executed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- MARKET NEWS & SENTIMENT ANALYSIS
-- =====================================================
CREATE TABLE market_news (
    news_id BIGSERIAL PRIMARY KEY,
    news_source VARCHAR(255),
    headline VARCHAR(500) NOT NULL,
    summary TEXT,
    article_url VARCHAR(500),
    published_at TIMESTAMP,
    sentiment_score DECIMAL(5, 2),
    -- -1 to +1 (negative to positive)
    sentiment_label VARCHAR(20),
    -- very_negative, negative, neutral, positive, very_positive
    related_symbols TEXT [],
    related_sectors TEXT [],
    impact_score DECIMAL(5, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE user_watchlist (
    watchlist_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    watchlist_name VARCHAR(255) NOT NULL,
    asset_symbols TEXT [],
    alert_conditions JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- SOCIAL FEATURES (Anonymous Comparison)
-- =====================================================
CREATE TABLE anonymized_user_data (
    anon_id BIGSERIAL PRIMARY KEY,
    age_bracket VARCHAR(20),
    -- '25-30', '31-35', etc.
    income_bracket VARCHAR(20),
    -- '50k-1L', '1L-2L', etc.
    city VARCHAR(100),
    occupation_category VARCHAR(100),
    savings_rate_percentile INTEGER,
    investment_percentage_percentile INTEGER,
    debt_to_income_percentile INTEGER,
    financial_health_score INTEGER,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- FEATURE FLAGS & A/B TESTING
-- =====================================================
CREATE TABLE feature_flags (
    flag_id BIGSERIAL PRIMARY KEY,
    flag_name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    is_enabled BOOLEAN DEFAULT FALSE,
    rollout_percentage INTEGER DEFAULT 0,
    target_user_segments TEXT [],
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE user_feature_flags (
    user_flag_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    flag_id BIGINT REFERENCES feature_flags(flag_id),
    is_enabled BOOLEAN DEFAULT FALSE,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, flag_id)
);
-- =====================================================
-- VIEWS FOR COMMON QUERIES
-- =====================================================
CREATE OR REPLACE VIEW user_monthly_summary AS
SELECT u.user_id,
    u.email,
    DATE_TRUNC('month', t.transaction_date) as month,
    SUM(
        CASE
            WHEN t.transaction_type = 'income' THEN t.amount
            ELSE 0
        END
    ) as total_income,
    SUM(
        CASE
            WHEN t.transaction_type = 'expense' THEN t.amount
            ELSE 0
        END
    ) as total_expenses,
    SUM(
        CASE
            WHEN t.transaction_type = 'income' THEN t.amount
            ELSE - t.amount
        END
    ) as net_cashflow
FROM users u
    LEFT JOIN transactions t ON u.user_id = t.user_id
WHERE t.transaction_date >= DATE_TRUNC('month', CURRENT_DATE - INTERVAL '12 months')
GROUP BY u.user_id,
    u.email,
    DATE_TRUNC('month', t.transaction_date);
CREATE OR REPLACE VIEW portfolio_performance AS
SELECT p.portfolio_id,
    p.user_id,
    p.portfolio_name,
    p.portfolio_type,
    SUM(h.invested_amount) as total_invested,
    SUM(h.current_value) as total_current_value,
    SUM(h.current_value - h.invested_amount) as total_gain_loss,
    ROUND(
        (
            (SUM(h.current_value) - SUM(h.invested_amount)) / NULLIF(SUM(h.invested_amount), 0) * 100
        )::numeric,
        2
    ) as return_percentage
FROM portfolios p
    LEFT JOIN holdings h ON p.portfolio_id = h.portfolio_id
WHERE h.is_active = TRUE
GROUP BY p.portfolio_id,
    p.user_id,
    p.portfolio_name,
    p.portfolio_type;
CREATE OR REPLACE VIEW user_financial_health AS
SELECT u.user_id,
    u.email,
    up.annual_income,
    up.risk_tolerance_score,
    COALESCE(SUM(ba.current_balance), 0) as total_bank_balance,
    COALESCE(
        (
            SELECT SUM(current_value)
            FROM holdings h
            WHERE h.user_id = u.user_id
                AND h.is_active = TRUE
        ),
        0
    ) as total_investment_value,
    COALESCE(
        (
            SELECT SUM(outstanding_balance)
            FROM debts d
            WHERE d.user_id = u.user_id
                AND d.is_active = TRUE
        ),
        0
    ) as total_debt,
    COALESCE(
        (
            SELECT net_worth
            FROM net_worth_snapshots nw
            WHERE nw.user_id = u.user_id
            ORDER BY snapshot_date DESC
            LIMIT 1
        ), 0
    ) as latest_net_worth
FROM users u
    LEFT JOIN user_profiles up ON u.user_id = up.user_id
    LEFT JOIN bank_accounts ba ON u.user_id = ba.user_id
    AND ba.is_active = TRUE
GROUP BY u.user_id,
    u.email,
    up.annual_income,
    up.risk_tolerance_score;
-- =====================================================
-- TRIGGERS FOR AUTOMATIC UPDATES
-- =====================================================
-- Trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column() RETURNS TRIGGER AS $$ BEGIN NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ language 'plpgsql';
-- Apply trigger to all tables with updated_at column
CREATE TRIGGER update_users_updated_at BEFORE
UPDATE ON users FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_user_profiles_updated_at BEFORE
UPDATE ON user_profiles FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_bank_accounts_updated_at BEFORE
UPDATE ON bank_accounts FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_transactions_updated_at BEFORE
UPDATE ON transactions FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_budgets_updated_at BEFORE
UPDATE ON budgets FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
-- =====================================================
-- INDEXES FOR PERFORMANCE
-- =====================================================
-- Transaction indexes
CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_date ON transactions(transaction_date);
CREATE INDEX idx_transactions_category ON transactions(category);
CREATE INDEX idx_transactions_amount ON transactions(amount);
-- Holdings indexes
CREATE INDEX idx_holdings_user_id ON holdings(user_id);
CREATE INDEX idx_holdings_portfolio_id ON holdings(portfolio_id);
CREATE INDEX idx_holdings_asset_type ON holdings(asset_type);
-- Budget indexes
CREATE INDEX idx_budgets_user_id ON budgets(user_id);
CREATE INDEX idx_budgets_dates ON budgets(start_date, end_date);
-- Notification indexes
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_created_at ON notifications(created_at DESC);
-- Audit log indexes
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_timestamp ON audit_logs(action_timestamp DESC);
-- =====================================================
-- INITIAL DATA SEEDING
-- =====================================================
-- Insert default transaction categories
INSERT INTO transaction_categories (category_name, category_type, icon, is_system)
VALUES ('Salary', 'income', 'salary', TRUE),
    ('Business Income', 'income', 'business', TRUE),
    ('Freelance', 'income', 'freelance', TRUE),
    (
        'Investment Returns',
        'income',
        'investment',
        TRUE
    ),
    ('Other Income', 'income', 'other', TRUE),
    ('Food & Dining', 'expense', 'restaurant', TRUE),
    ('Groceries', 'expense', 'shopping_cart', TRUE),
    (
        'Transportation',
        'expense',
        'directions_car',
        TRUE
    ),
    ('Shopping', 'expense', 'shopping_bag', TRUE),
    ('Entertainment', 'expense', 'movie', TRUE),
    ('Bills & Utilities', 'expense', 'receipt', TRUE),
    ('Healthcare', 'expense', 'local_hospital', TRUE),
    ('Education', 'expense', 'school', TRUE),
    ('Travel', 'expense', 'flight', TRUE),
    ('Insurance', 'expense', 'security', TRUE),
    ('EMI/Loan', 'expense', 'account_balance', TRUE),
    ('Rent', 'expense', 'home', TRUE),
    ('Investment', 'expense', 'trending_up', TRUE),
    ('Personal Care', 'expense', 'spa', TRUE),
    ('Other Expenses', 'expense', 'more', TRUE);
-- Insert default achievements
INSERT INTO achievements (
        achievement_name,
        achievement_type,
        description,
        icon,
        criteria,
        reward_points
    )
VALUES (
        'First Budget',
        'budget_streak',
        'Created your first budget',
        'budget_icon',
        '{"budgets_created": 1}',
        100
    ),
    (
        '7 Day Streak',
        'budget_streak',
        'Stayed within budget for 7 days',
        'streak_icon',
        '{"days_under_budget": 7}',
        150
    ),
    (
        'First Investment',
        'investment_milestone',
        'Made your first investment',
        'investment_icon',
        '{"investments_count": 1}',
        200
    ),
    (
        '₹1 Lakh Saved',
        'savings_milestone',
        'Reached ₹1 lakh in savings',
        'savings_icon',
        '{"total_savings": 100000}',
        500
    ),
    (
        'Debt Free',
        'goal_achieved',
        'Paid off all debts',
        'celebration_icon',
        '{"total_debt": 0}',
        1000
    ),
    (
        'Emergency Fund Ready',
        'savings_milestone',
        'Built 6 months emergency fund',
        'shield_icon',
        '{"emergency_fund_months": 6}',
        750
    ),
    (
        'Portfolio Diversified',
        'investment_milestone',
        'Invested in 5 different asset types',
        'diversification_icon',
        '{"asset_types_count": 5}',
        400
    );
-- =====================================================
-- END OF SCHEMA
-- =====================================================