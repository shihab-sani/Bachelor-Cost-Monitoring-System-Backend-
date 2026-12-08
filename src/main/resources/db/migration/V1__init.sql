CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       name VARCHAR(120) NOT NULL,
                       email VARCHAR(180) NOT NULL UNIQUE,
                       password_hash VARCHAR(100) NOT NULL,
                       role VARCHAR(20) NOT NULL,
                       access_level VARCHAR(20) NOT NULL,
                       permissions JSONB NOT NULL DEFAULT '[]',
                       active BOOLEAN NOT NULL DEFAULT TRUE,
                       must_change_password BOOLEAN NOT NULL DEFAULT FALSE,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                       version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE refresh_tokens (
                                id UUID PRIMARY KEY,
                                user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                token_hash VARCHAR(128) NOT NULL UNIQUE,
                                expires_at TIMESTAMPTZ NOT NULL,
                                revoked BOOLEAN NOT NULL DEFAULT FALSE,
                                created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_refresh_user ON refresh_tokens(user_id);

CREATE TABLE houses (
                        id UUID PRIMARY KEY,
                        name VARCHAR(120) NOT NULL,
                        owner_id UUID NOT NULL REFERENCES users(id),
                        created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE members (
                         id UUID PRIMARY KEY,
                         house_id UUID NOT NULL REFERENCES houses(id) ON DELETE CASCADE,
                         name VARCHAR(120) NOT NULL,
                         user_id UUID REFERENCES users(id) ON DELETE SET NULL,
                         active BOOLEAN NOT NULL DEFAULT TRUE,
                         created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                         updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                         version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_members_house ON members(house_id);

CREATE TABLE billing_months (
                                id UUID PRIMARY KEY,
                                house_id UUID NOT NULL REFERENCES houses(id) ON DELETE CASCADE,
                                year INT NOT NULL,
                                month INT NOT NULL CHECK (month BETWEEN 1 AND 12),
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    closed_by UUID REFERENCES users(id),
    closed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version BIGINT NOT NULL DEFAULT 0,
    UNIQUE (house_id, year, month)
);

CREATE TABLE meal_entries (
                              id UUID PRIMARY KEY,
                              month_id UUID NOT NULL REFERENCES billing_months(id) ON DELETE CASCADE,
                              member_id UUID NOT NULL REFERENCES members(id) ON DELETE CASCADE,
                              entry_date DATE NOT NULL,
                              lunch INT NOT NULL DEFAULT 0,
                              dinner INT NOT NULL DEFAULT 0,
                              created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                              updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                              version BIGINT NOT NULL DEFAULT 0,
                              UNIQUE (month_id, member_id, entry_date)
);
CREATE INDEX idx_meals_month ON meal_entries(month_id);

CREATE TABLE bazar_items (
                             id UUID PRIMARY KEY,
                             month_id UUID NOT NULL REFERENCES billing_months(id) ON DELETE CASCADE,
                             member_id UUID NOT NULL REFERENCES members(id) ON DELETE CASCADE,
                             entry_date DATE NOT NULL,
                             item_name VARCHAR(200) NOT NULL,
                             price NUMERIC(12,2) NOT NULL,
                             created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                             updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                             version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_bazar_month ON bazar_items(month_id);

CREATE TABLE utility_items (
                               id UUID PRIMARY KEY,
                               month_id UUID NOT NULL REFERENCES billing_months(id) ON DELETE CASCADE,
                               name VARCHAR(120) NOT NULL,
                               amount NUMERIC(12,2) NOT NULL,
                               split_type VARCHAR(20) NOT NULL,
                               fixed_per_person NUMERIC(12,2),
                               created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                               updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                               version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_utility_month ON utility_items(month_id);

CREATE TABLE utility_splits (
                                id UUID PRIMARY KEY,
                                utility_item_id UUID NOT NULL REFERENCES utility_items(id) ON DELETE CASCADE,
                                member_id UUID NOT NULL REFERENCES members(id) ON DELETE CASCADE,
                                amount NUMERIC(12,2) NOT NULL
);

CREATE TABLE month_summaries (
                                 id UUID PRIMARY KEY,
                                 month_id UUID NOT NULL REFERENCES billing_months(id) ON DELETE CASCADE,
                                 member_id UUID NOT NULL REFERENCES members(id) ON DELETE CASCADE,
                                 meals INT NOT NULL,
                                 bazar NUMERIC(12,2) NOT NULL,
                                 meal_cost NUMERIC(12,2) NOT NULL,
                                 remaining NUMERIC(12,2) NOT NULL,
                                 utility_share NUMERIC(12,2) NOT NULL,
                                 payable NUMERIC(12,2) NOT NULL,
                                 per_meal_rate NUMERIC(12,4) NOT NULL,
                                 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                 UNIQUE (month_id, member_id)
);

CREATE TABLE audit_logs (
                            id UUID PRIMARY KEY,
                            user_id UUID REFERENCES users(id) ON DELETE SET NULL,
                            user_name VARCHAR(120),
                            action VARCHAR(40) NOT NULL,
                            entity_type VARCHAR(80),
                            entity_id VARCHAR(80),
                            old_value JSONB,
                            new_value JSONB,
                            description TEXT,
                            ip VARCHAR(60),
                            created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_audit_created ON audit_logs(created_at DESC);
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);

CREATE TABLE conversations (
                               id UUID PRIMARY KEY,
                               house_id UUID NOT NULL REFERENCES houses(id) ON DELETE CASCADE,
                               type VARCHAR(20) NOT NULL,
                               name VARCHAR(120),
                               created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_conv_house ON conversations(house_id);

CREATE TABLE conv_participants (
                                   conversation_id UUID NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
                                   user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                   last_read_at TIMESTAMPTZ,
                                   PRIMARY KEY (conversation_id, user_id)
);

CREATE TABLE messages (
                          id UUID PRIMARY KEY,
                          conversation_id UUID NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
                          sender_id UUID REFERENCES users(id) ON DELETE SET NULL,
                          sender_name VARCHAR(120),
                          body TEXT NOT NULL,
                          system BOOLEAN NOT NULL DEFAULT FALSE,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_msg_conv ON messages(conversation_id, created_at DESC);

CREATE TABLE device_tokens (
                               id UUID PRIMARY KEY,
                               user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                               fcm_token VARCHAR(500) NOT NULL,
                               platform VARCHAR(20) NOT NULL,
                               created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                               UNIQUE (user_id, fcm_token)
);
