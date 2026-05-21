-- =====================================================
-- PERSONAL FINANCE & AI INVESTMENT ADVISOR PLATFORM
-- DATABASE SCHEMA (PostgreSQL)
-- =====================================================
-- Create Database
CREATE DATABASE IF NOT EXISTS finance_db;
-- =====================================================
-- USER MANAGEMENT SCHEMA
-- =====================================================
CREATE TABLE users (
    user_id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    mobile VARCHAR(20),
    date_of_birth DATE,
    profile_picture_url VARCHAR(500),
    country_code VARCHAR(10) DEFAULT 'IN',
    currency VARCHAR(10) DEFAULT 'INR',
    timezone VARCHAR(50) DEFAULT 'Asia/Kolkata',
    is_verified BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    email_verified_at TIMESTAMP,
    mobile_verified_at TIMESTAMP,
    last_login_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE user_profiles (
    profile_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    occupation VARCHAR(100),
    employer VARCHAR(200),
    annual_income DECIMAL(15, 2),
    marital_status VARCHAR(20),
    dependents INTEGER DEFAULT 0,
    education_level VARCHAR(50),
    risk_tolerance_score INTEGER CHECK (
        risk_tolerance_score >= 0
        AND risk_tolerance_score <= 100
    ),
    financial_goals TEXT [],
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE user_sessions (
    session_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    session_token VARCHAR(500) UNIQUE NOT NULL,
    device_id VARCHAR(255),
    device_type VARCHAR(50),
    ip_address INET,
    user_agent TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE user_security (
    security_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    two_factor_enabled BOOLEAN DEFAULT FALSE,
    two_factor_secret VARCHAR(100),
    backup_codes TEXT [],
    pin_hash VARCHAR(255),
    biometric_enabled BOOLEAN DEFAULT FALSE,
    security_questions JSONB,
    failed_login_attempts INTEGER DEFAULT 0,
    locked_until TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE families (
    family_id BIGSERIAL PRIMARY KEY,
    family_name VARCHAR(200),
    created_by BIGINT REFERENCES users(user_id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE family_members (
    member_id BIGSERIAL PRIMARY KEY,
    family_id BIGINT REFERENCES families(family_id) ON DELETE CASCADE,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    role VARCHAR(20) CHECK (role IN ('admin', 'member', 'viewer')),
    permissions JSONB,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(family_id, user_id)
);
-- =====================================================
-- BANK & ACCOUNT INTEGRATION
-- =====================================================
CREATE TABLE bank_connections (
    connection_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    provider VARCHAR(50),
    -- Plaid, Yodlee, etc.
    provider_account_id VARCHAR(255),
    institution_name VARCHAR(255),
    institution_id VARCHAR(100),
    connection_status VARCHAR(20) DEFAULT 'active',
    last_synced_at TIMESTAMP,
    access_token_encrypted TEXT,
    refresh_token_encrypted TEXT,
    consent_expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE bank_accounts (
    account_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    connection_id BIGINT REFERENCES bank_connections(connection_id) ON DELETE CASCADE,
    account_name VARCHAR(255) NOT NULL,
    account_type VARCHAR(50),
    -- savings, checking, credit_card, loan
    account_number_masked VARCHAR(50),
    account_number_encrypted TEXT,
    ifsc_code VARCHAR(20),
    bank_name VARCHAR(255),
    branch_name VARCHAR(255),
    current_balance DECIMAL(15, 2),
    available_balance DECIMAL(15, 2),
    credit_limit DECIMAL(15, 2),
    currency VARCHAR(10) DEFAULT 'INR',
    is_primary BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    last_synced_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE cards (
    card_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    account_id BIGINT REFERENCES bank_accounts(account_id),
    card_type VARCHAR(20),
    -- credit, debit
    card_network VARCHAR(20),
    -- Visa, Mastercard, RuPay
    card_number_masked VARCHAR(20),
    card_holder_name VARCHAR(255),
    expiry_month INTEGER,
    expiry_year INTEGER,
    credit_limit DECIMAL(15, 2),
    outstanding_balance DECIMAL(15, 2),
    min_payment_due DECIMAL(15, 2),
    due_date DATE,
    billing_cycle_day INTEGER,
    reward_points INTEGER DEFAULT 0,
    cashback_earned DECIMAL(10, 2) DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- TRANSACTION MANAGEMENT
-- =====================================================
CREATE TABLE transactions (
    transaction_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    account_id BIGINT REFERENCES bank_accounts(account_id),
    transaction_type VARCHAR(20) CHECK (
        transaction_type IN ('income', 'expense', 'transfer')
    ),
    amount DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR',
    category VARCHAR(100),
    subcategory VARCHAR(100),
    merchant_name VARCHAR(255),
    description TEXT,
    transaction_date TIMESTAMP NOT NULL,
    posted_date TIMESTAMP,
    payment_method VARCHAR(50),
    -- cash, card, upi, netbanking, cheque
    payment_reference VARCHAR(255),
    location_lat DECIMAL(10, 8),
    location_lng DECIMAL(11, 8),
    location_name VARCHAR(255),
    is_recurring BOOLEAN DEFAULT FALSE,
    recurring_pattern_id BIGINT,
    is_split BOOLEAN DEFAULT FALSE,
    parent_transaction_id BIGINT REFERENCES transactions(transaction_id),
    tags TEXT [],
    notes TEXT,
    receipt_urls TEXT [],
    is_reviewed BOOLEAN DEFAULT FALSE,
    is_excluded_from_budget BOOLEAN DEFAULT FALSE,
    fraud_score DECIMAL(5, 2),
    categorization_confidence DECIMAL(5, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_transactions_user_date ON transactions(user_id, transaction_date DESC);
CREATE INDEX idx_transactions_category ON transactions(category);
CREATE INDEX idx_transactions_merchant ON transactions(merchant_name);
CREATE TABLE transaction_categories (
    category_id BIGSERIAL PRIMARY KEY,
    category_name VARCHAR(100) UNIQUE NOT NULL,
    parent_category_id BIGINT REFERENCES transaction_categories(category_id),
    category_type VARCHAR(20) CHECK (category_type IN ('income', 'expense')),
    icon VARCHAR(50),
    color VARCHAR(20),
    is_system BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE merchant_mappings (
    mapping_id BIGSERIAL PRIMARY KEY,
    merchant_pattern VARCHAR(255) NOT NULL,
    standardized_name VARCHAR(255) NOT NULL,
    category VARCHAR(100),
    merchant_type VARCHAR(50),
    logo_url VARCHAR(500),
    is_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE recurring_transactions (
    recurring_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    transaction_type VARCHAR(20),
    amount DECIMAL(15, 2),
    category VARCHAR(100),
    merchant_name VARCHAR(255),
    description TEXT,
    frequency VARCHAR(20),
    -- daily, weekly, monthly, quarterly, yearly
    start_date DATE NOT NULL,
    end_date DATE,
    next_expected_date DATE,
    day_of_month INTEGER,
    is_active BOOLEAN DEFAULT TRUE,
    confidence_score DECIMAL(5, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE split_transactions (
    split_id BIGSERIAL PRIMARY KEY,
    parent_transaction_id BIGINT REFERENCES transactions(transaction_id) ON DELETE CASCADE,
    user_id BIGINT REFERENCES users(user_id),
    amount DECIMAL(15, 2),
    category VARCHAR(100),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- BUDGET MANAGEMENT
-- =====================================================
CREATE TABLE budgets (
    budget_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    family_id BIGINT REFERENCES families(family_id),
    budget_name VARCHAR(255) NOT NULL,
    budget_type VARCHAR(20) DEFAULT 'monthly',
    -- monthly, quarterly, yearly, custom
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_amount DECIMAL(15, 2),
    spent_amount DECIMAL(15, 2) DEFAULT 0,
    rollover_enabled BOOLEAN DEFAULT FALSE,
    rollover_amount DECIMAL(15, 2) DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE budget_categories (
    budget_category_id BIGSERIAL PRIMARY KEY,
    budget_id BIGINT REFERENCES budgets(budget_id) ON DELETE CASCADE,
    category VARCHAR(100) NOT NULL,
    allocated_amount DECIMAL(15, 2) NOT NULL,
    spent_amount DECIMAL(15, 2) DEFAULT 0,
    percentage_of_total DECIMAL(5, 2),
    alert_threshold DECIMAL(5, 2) DEFAULT 80,
    alert_enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE budget_alerts (
    alert_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    budget_category_id BIGINT REFERENCES budget_categories(budget_category_id) ON DELETE CASCADE,
    alert_type VARCHAR(50),
    -- threshold_reached, overspent, unusual_spending
    alert_message TEXT,
    percentage_used DECIMAL(5, 2),
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- INVESTMENT & PORTFOLIO MANAGEMENT
-- =====================================================
CREATE TABLE portfolios (
    portfolio_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    portfolio_name VARCHAR(255) NOT NULL,
    portfolio_type VARCHAR(50),
    -- retirement, education, wealth, custom
    target_amount DECIMAL(18, 2),
    target_date DATE,
    risk_level VARCHAR(20),
    -- conservative, moderate, aggressive
    current_value DECIMAL(18, 2) DEFAULT 0,
    invested_amount DECIMAL(18, 2) DEFAULT 0,
    returns_amount DECIMAL(18, 2) DEFAULT 0,
    xirr DECIMAL(8, 4),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE holdings (
    holding_id BIGSERIAL PRIMARY KEY,
    portfolio_id BIGINT REFERENCES portfolios(portfolio_id) ON DELETE CASCADE,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    asset_type VARCHAR(50),
    -- stock, mutual_fund, etf, bond, fd, nps, ppf, crypto, gold
    asset_symbol VARCHAR(50),
    asset_name VARCHAR(255) NOT NULL,
    asset_isin VARCHAR(50),
    quantity DECIMAL(18, 8),
    average_buy_price DECIMAL(15, 2),
    current_price DECIMAL(15, 2),
    invested_amount DECIMAL(18, 2),
    current_value DECIMAL(18, 2),
    unrealized_gain_loss DECIMAL(18, 2),
    realized_gain_loss DECIMAL(18, 2) DEFAULT 0,
    return_percentage DECIMAL(8, 4),
    buy_date DATE,
    maturity_date DATE,
    interest_rate DECIMAL(8, 4),
    broker_name VARCHAR(100),
    demat_account VARCHAR(100),
    folio_number VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_holdings_user_asset ON holdings(user_id, asset_type);
CREATE INDEX idx_holdings_symbol ON holdings(asset_symbol);
CREATE TABLE transactions_investment (
    inv_transaction_id BIGSERIAL PRIMARY KEY,
    holding_id BIGINT REFERENCES holdings(holding_id) ON DELETE CASCADE,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    transaction_type VARCHAR(20),
    -- buy, sell, dividend, interest, bonus, split
    quantity DECIMAL(18, 8),
    price DECIMAL(15, 2),
    amount DECIMAL(18, 2) NOT NULL,
    fees DECIMAL(10, 2) DEFAULT 0,
    tax DECIMAL(10, 2) DEFAULT 0,
    net_amount DECIMAL(18, 2),
    transaction_date TIMESTAMP NOT NULL,
    settlement_date DATE,
    order_id VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE dividends (
    dividend_id BIGSERIAL PRIMARY KEY,
    holding_id BIGINT REFERENCES holdings(holding_id) ON DELETE CASCADE,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    dividend_amount DECIMAL(15, 2) NOT NULL,
    tax_deducted DECIMAL(15, 2) DEFAULT 0,
    net_dividend DECIMAL(15, 2),
    dividend_date DATE NOT NULL,
    payment_date DATE,
    ex_dividend_date DATE,
    dividend_type VARCHAR(20),
    -- interim, final
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE sip_plans (
    sip_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    holding_id BIGINT REFERENCES holdings(holding_id),
    fund_name VARCHAR(255) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    frequency VARCHAR(20),
    -- weekly, monthly, quarterly
    start_date DATE NOT NULL,
    end_date DATE,
    sip_day INTEGER,
    -- Day of month for monthly SIP
    next_installment_date DATE,
    total_invested DECIMAL(18, 2) DEFAULT 0,
    current_value DECIMAL(18, 2) DEFAULT 0,
    returns DECIMAL(18, 2) DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    auto_debit_enabled BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE market_data (
    market_data_id BIGSERIAL PRIMARY KEY,
    asset_symbol VARCHAR(50) NOT NULL,
    asset_type VARCHAR(50),
    date DATE NOT NULL,
    open_price DECIMAL(15, 2),
    high_price DECIMAL(15, 2),
    low_price DECIMAL(15, 2),
    close_price DECIMAL(15, 2),
    volume BIGINT,
    nav DECIMAL(15, 2),
    -- For mutual funds
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(asset_symbol, date)
);
CREATE INDEX idx_market_data_symbol_date ON market_data(asset_symbol, date DESC);
-- =====================================================
-- FINANCIAL GOALS
-- =====================================================
CREATE TABLE financial_goals (
    goal_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    family_id BIGINT REFERENCES families(family_id),
    goal_name VARCHAR(255) NOT NULL,
    goal_type VARCHAR(50),
    -- retirement, education, house, vacation, emergency_fund, custom
    target_amount DECIMAL(18, 2) NOT NULL,
    current_amount DECIMAL(18, 2) DEFAULT 0,
    target_date DATE NOT NULL,
    priority INTEGER CHECK (
        priority >= 1
        AND priority <= 5
    ),
    risk_tolerance VARCHAR(20),
    recommended_allocation JSONB,
    linked_portfolio_id BIGINT REFERENCES portfolios(portfolio_id),
    monthly_contribution DECIMAL(15, 2),
    progress_percentage DECIMAL(5, 2),
    probability_of_success DECIMAL(5, 2),
    status VARCHAR(20) DEFAULT 'active',
    -- active, achieved, abandoned
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE goal_milestones (
    milestone_id BIGSERIAL PRIMARY KEY,
    goal_id BIGINT REFERENCES financial_goals(goal_id) ON DELETE CASCADE,
    milestone_name VARCHAR(255),
    target_amount DECIMAL(18, 2),
    target_date DATE,
    is_achieved BOOLEAN DEFAULT FALSE,
    achieved_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- CREDIT SCORE & DEBT MANAGEMENT
-- =====================================================
CREATE TABLE credit_scores (
    score_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    credit_bureau VARCHAR(50),
    -- CIBIL, Experian, Equifax, CRIF
    credit_score INTEGER,
    score_date DATE NOT NULL,
    score_change INTEGER,
    factors_affecting TEXT [],
    report_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE debts (
    debt_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    debt_type VARCHAR(50),
    -- home_loan, personal_loan, car_loan, education_loan, credit_card, other
    creditor_name VARCHAR(255),
    principal_amount DECIMAL(15, 2) NOT NULL,
    outstanding_balance DECIMAL(15, 2) NOT NULL,
    interest_rate DECIMAL(8, 4),
    emi_amount DECIMAL(15, 2),
    tenure_months INTEGER,
    remaining_months INTEGER,
    start_date DATE NOT NULL,
    end_date DATE,
    payment_day INTEGER,
    next_payment_date DATE,
    total_interest_paid DECIMAL(15, 2) DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE debt_payments (
    payment_id BIGSERIAL PRIMARY KEY,
    debt_id BIGINT REFERENCES debts(debt_id) ON DELETE CASCADE,
    payment_date DATE NOT NULL,
    principal_paid DECIMAL(15, 2),
    interest_paid DECIMAL(15, 2),
    total_paid DECIMAL(15, 2) NOT NULL,
    outstanding_after_payment DECIMAL(15, 2),
    payment_type VARCHAR(20),
    -- regular, prepayment, extra
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- INSURANCE MANAGEMENT
-- =====================================================
CREATE TABLE insurance_policies (
    policy_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    policy_type VARCHAR(50),
    -- life, health, vehicle, home, travel
    policy_number VARCHAR(100) UNIQUE,
    insurance_company VARCHAR(255),
    policy_holder_name VARCHAR(255),
    insured_members TEXT [],
    sum_assured DECIMAL(15, 2),
    premium_amount DECIMAL(15, 2),
    premium_frequency VARCHAR(20),
    -- monthly, quarterly, half_yearly, yearly
    policy_start_date DATE NOT NULL,
    policy_end_date DATE NOT NULL,
    renewal_date DATE,
    payment_mode VARCHAR(50),
    nominee_name VARCHAR(255),
    nominee_relation VARCHAR(50),
    claim_settled_count INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    document_urls TEXT [],
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE insurance_claims (
    claim_id BIGSERIAL PRIMARY KEY,
    policy_id BIGINT REFERENCES insurance_policies(policy_id) ON DELETE CASCADE,
    claim_number VARCHAR(100),
    claim_date DATE NOT NULL,
    claim_amount DECIMAL(15, 2),
    settled_amount DECIMAL(15, 2),
    claim_status VARCHAR(50),
    -- submitted, under_review, approved, rejected, settled
    claim_reason TEXT,
    settlement_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- SUBSCRIPTIONS & RECURRING EXPENSES
-- =====================================================
CREATE TABLE subscriptions (
    subscription_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    service_name VARCHAR(255) NOT NULL,
    service_category VARCHAR(100),
    -- streaming, software, gaming, fitness, other
    amount DECIMAL(10, 2) NOT NULL,
    billing_frequency VARCHAR(20),
    -- monthly, quarterly, yearly
    billing_day INTEGER,
    start_date DATE NOT NULL,
    next_billing_date DATE,
    end_date DATE,
    cancellation_deadline DATE,
    payment_method VARCHAR(50),
    card_id BIGINT REFERENCES cards(card_id),
    auto_renewal BOOLEAN DEFAULT TRUE,
    is_active BOOLEAN DEFAULT TRUE,
    annual_cost DECIMAL(10, 2),
    usage_score INTEGER CHECK (
        usage_score >= 0
        AND usage_score <= 10
    ),
    cost_effectiveness_score DECIMAL(5, 2),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- BILLS & REMINDERS
-- =====================================================
CREATE TABLE bills (
    bill_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    bill_type VARCHAR(50),
    -- electricity, water, gas, internet, mobile, rent, other
    biller_name VARCHAR(255) NOT NULL,
    account_number VARCHAR(100),
    amount DECIMAL(10, 2),
    due_date DATE NOT NULL,
    payment_date DATE,
    payment_status VARCHAR(20) DEFAULT 'pending',
    -- pending, paid, overdue
    late_fee DECIMAL(10, 2) DEFAULT 0,
    is_recurring BOOLEAN DEFAULT TRUE,
    recurrence_pattern VARCHAR(20),
    -- monthly, quarterly, yearly
    reminder_enabled BOOLEAN DEFAULT TRUE,
    reminder_days_before INTEGER DEFAULT 3,
    auto_pay_enabled BOOLEAN DEFAULT FALSE,
    payment_account_id BIGINT REFERENCES bank_accounts(account_id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- =====================================================
-- NET WORTH TRACKING
-- =====================================================
CREATE TABLE net_worth_snapshots (
    snapshot_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    snapshot_date DATE NOT NULL,
    total_assets DECIMAL(18, 2) NOT NULL,
    total_liabilities DECIMAL(18, 2) NOT NULL,
    net_worth DECIMAL(18, 2) NOT NULL,
    assets_breakdown JSONB,
    liabilities_breakdown JSONB,
    month_on_month_change DECIMAL(18, 2),
    year_on_year_change DECIMAL(18, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, snapshot_date)
);
CREATE INDEX idx_net_worth_user_date ON net_worth_snapshots(user_id, snapshot_date DESC);
-- =====================================================
-- AI/ML PREDICTIONS & ANALYTICS
-- =====================================================
CREATE TABLE ai_predictions (
    prediction_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    prediction_type VARCHAR(50),
    -- expense, cashflow, net_worth, investment_return, risk_score
    prediction_date DATE NOT NULL,
    prediction_horizon VARCHAR(20),
    -- next_month, next_quarter, next_year, 5_years
    predicted_value DECIMAL(18, 2),
    confidence_interval_lower DECIMAL(18, 2),
    confidence_interval_upper DECIMAL(18, 2),
    confidence_score DECIMAL(5, 2),
    model_version VARCHAR(20),
    features_used JSONB,
    actual_value DECIMAL(18, 2),
    prediction_accuracy DECIMAL(5, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE financial_insights (
    insight_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(user_id) ON DELETE CASCADE,
    insight_type VARCHAR(50),
    -- savings_opportunity, overspending, investment_advice, goal_alert
    insight_category VARCHAR(100),
    insight_title VARCHAR(255) NOT NULL,
    insight_description TEXT NOT NULL,
    insight_priority INTEGER CHECK (
        insight_priority >= 1
        AND insight_priority <= 5
    ),
    actionable_items TEXT [],
    potential_savings DECIMAL(15, 2),
    impact_score DECIMAL(5, 2),
    is_read BOOLEAN DEFAULT FALSE,
    is_acted_upon BOOLEAN DEFAULT FALSE,
    valid_until DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_insights_user_unread ON financial_insights(user_id, is_read);
risk_level VARCHAR(20),
expected_return_rate DOUBLE,
FOREIGN KEY (user_id) REFERENCES users(user_id)
);
CREATE TABLE IF NOT EXISTS financial_goals (
    goal_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    goal_name VARCHAR(100),
    target_amount DOUBLE,
    current_amount DOUBLE DEFAULT 0.0,
    target_date DATE,
    status VARCHAR(50) DEFAULT 'IN_PROGRESS',
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
CREATE TABLE IF NOT EXISTS insights (
    insight_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    insight_type VARCHAR(50),
    -- e.g., 'BUDGET_WARNING', 'INVESTMENT_OPPORTUNITY', 'SAVINGS_GOAL'
    message TEXT,
    action_item VARCHAR(255),
    date_generated DATE,
    is_read BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
-- Money Manager Ex Equivalent Modules
CREATE TABLE IF NOT EXISTS accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    account_name VARCHAR(100),
    account_type VARCHAR(50),
    -- e.g., 'Checking', 'Savings', 'Credit Card', 'Cash'
    balance DOUBLE DEFAULT 0.0,
    currency VARCHAR(10),
    bank_name VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
CREATE TABLE IF NOT EXISTS categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    name VARCHAR(100),
    type VARCHAR(20),
    -- 'Income' or 'Expense'
    parent_category_id INT,
    -- For subcategories
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (parent_category_id) REFERENCES categories(category_id)
);
CREATE TABLE IF NOT EXISTS payees (
    payee_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    name VARCHAR(100),
    notes TEXT,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
CREATE TABLE IF NOT EXISTS assets (
    asset_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    asset_name VARCHAR(100),
    asset_type VARCHAR(50),
    -- e.g., 'Property', 'Vehicle', 'Art'
    value DOUBLE,
    change_rate DOUBLE DEFAULT 0.0,
    -- Annual depreciation or appreciation percentage
    purchase_date DATE,
    currency VARCHAR(10),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
CREATE TABLE IF NOT EXISTS scheduled_transactions (
    schedule_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    account_id INT,
    -- Source or destination account
    payee_id INT,
    category_id INT,
    amount DOUBLE,
    type VARCHAR(20),
    -- 'Income', 'Expense', 'Transfer'
    frequency VARCHAR(50),
    -- e.g., 'DAILY', 'WEEKLY', 'MONTHLY', 'YEARLY'
    next_due_date DATE,
    currency VARCHAR(10),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (account_id) REFERENCES accounts(account_id),
    FOREIGN KEY (payee_id) REFERENCES payees(payee_id),
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
);
CREATE TABLE IF NOT EXISTS attachments (
    attachment_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    ref_type VARCHAR(50),
    -- e.g., 'Transaction', 'Asset', 'Account'
    ref_id INT,
    -- ID of the specific transaction/asset
    file_path TEXT,
    file_name VARCHAR(255),
    upload_date DATE,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
CREATE TABLE IF NOT EXISTS mmex_transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    account_id INT,
    payee_id INT,
    category_id INT,
    date DATE,
    amount DOUBLE,
    type VARCHAR(20),
    -- 'Income', 'Expense', 'Transfer'
    status VARCHAR(20),
    -- 'Reconciled', 'Cleared', 'Void'
    notes TEXT,
    currency VARCHAR(10),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (account_id) REFERENCES accounts(account_id),
    FOREIGN KEY (payee_id) REFERENCES payees(payee_id),
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
);