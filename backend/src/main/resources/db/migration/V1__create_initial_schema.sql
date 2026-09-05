CREATE TABLE users
(
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    created_at       DATETIME(6)  NOT NULL,
    updated_at       DATETIME(6)  NOT NULL,
    email            VARCHAR(100) NOT NULL,
    password         VARCHAR(100) NOT NULL,
    full_name        VARCHAR(100) NOT NULL,
    avatar_url       TEXT         NULL,
    avatar_public_id VARCHAR(255) NULL,
    system_role      VARCHAR(20)  NOT NULL,
    status           VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX            idx_users_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE weddings
(
    id                      BIGINT         NOT NULL AUTO_INCREMENT,
    created_at              DATETIME(6)    NOT NULL,
    updated_at              DATETIME(6)    NOT NULL,
    version                 BIGINT         NOT NULL DEFAULT 0,
    created_by              BIGINT         NOT NULL,
    wedding_date            DATE           NOT NULL,
    wedding_time            TIME(6)        NULL,
    wedding_name            VARCHAR(150)   NOT NULL,
    location                VARCHAR(255)   NULL,
    style                   VARCHAR(100)   NULL,
    total_budget            DECIMAL(15, 2) NOT NULL,
    guest_count_est         INT            NOT NULL,
    couple_avatar_url       TEXT           NULL,
    couple_avatar_public_id VARCHAR(255)   NULL,
    CONSTRAINT pk_weddings PRIMARY KEY (id),
    CONSTRAINT fk_weddings_created_by
        FOREIGN KEY (created_by) REFERENCES users (id),
    INDEX                   idx_weddings_created_by (created_by),
    INDEX                   idx_weddings_wedding_date (wedding_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE wedding_members
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    wedding_id BIGINT      NOT NULL,
    user_id    BIGINT      NOT NULL,
    role       VARCHAR(20) NOT NULL,
    joined_at  DATETIME(6) NOT NULL,
    CONSTRAINT pk_wedding_members PRIMARY KEY (id),
    CONSTRAINT uk_wedding_members_wedding_user UNIQUE (wedding_id, user_id),
    CONSTRAINT fk_wedding_members_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings (id),
    CONSTRAINT fk_wedding_members_user
        FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX      idx_wedding_members_user (user_id),
    INDEX      idx_wedding_members_wedding_role (wedding_id, role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE member_invitations
(
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    created_at    DATETIME(6)  NOT NULL,
    updated_at    DATETIME(6)  NOT NULL,
    wedding_id    BIGINT       NOT NULL,
    invited_by    BIGINT       NOT NULL,
    invitee_email VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    token_hash    VARCHAR(64)  NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    expires_at    DATETIME(6)  NOT NULL,
    CONSTRAINT pk_member_invitations PRIMARY KEY (id),
    CONSTRAINT uk_member_invitations_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_member_invitations_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings (id),
    CONSTRAINT fk_member_invitations_invited_by
        FOREIGN KEY (invited_by) REFERENCES users (id),
    INDEX         idx_member_invitations_wedding_status (wedding_id, status),
    INDEX         idx_member_invitations_email (invitee_email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tasks
(
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    created_at         DATETIME(6)  NOT NULL,
    updated_at         DATETIME(6)  NOT NULL,
    version            BIGINT       NOT NULL DEFAULT 0,
    wedding_id         BIGINT       NOT NULL,
    title              VARCHAR(200) NOT NULL,
    category           VARCHAR(50)  NOT NULL,
    priority           VARCHAR(20)  NOT NULL DEFAULT 'MEDIUM',
    assigned_member_id BIGINT       NULL,
    deadline           DATE         NULL,
    status             VARCHAR(20)  NOT NULL,
    note               TEXT         NULL,
    CONSTRAINT pk_tasks PRIMARY KEY (id),
    CONSTRAINT fk_tasks_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings (id),
    CONSTRAINT fk_tasks_assigned_member
        FOREIGN KEY (assigned_member_id) REFERENCES wedding_members (id),
    INDEX              idx_tasks_wedding_status (wedding_id, status),
    INDEX              idx_tasks_wedding_deadline (wedding_id, deadline),
    INDEX              idx_tasks_assigned_member (assigned_member_id),
    INDEX              idx_tasks_wedding_category (wedding_id, category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE budget_items
(
    id             BIGINT         NOT NULL AUTO_INCREMENT,
    created_at     DATETIME(6)    NOT NULL,
    updated_at     DATETIME(6)    NOT NULL,
    version        BIGINT         NOT NULL DEFAULT 0,
    wedding_id     BIGINT         NOT NULL,
    category       VARCHAR(50)    NOT NULL,
    item_name      VARCHAR(150)   NOT NULL,
    estimated_cost DECIMAL(15, 2) NOT NULL,
    actual_cost    DECIMAL(15, 2) NULL,
    payment_status VARCHAR(20)    NOT NULL,
    paid_at        DATE           NULL,
    deleted_at     DATETIME(6)    NULL,
    CONSTRAINT pk_budget_items PRIMARY KEY (id),
    CONSTRAINT fk_budget_items_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings (id),
    INDEX          idx_budget_items_wedding_payment (wedding_id, payment_status),
    INDEX          idx_budget_items_wedding_category (wedding_id, category),
    INDEX          idx_budget_items_wedding_deleted (wedding_id, deleted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE guest_groups
(
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    version     BIGINT       NOT NULL DEFAULT 0,
    wedding_id  BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description TEXT         NULL,
    CONSTRAINT pk_guest_groups PRIMARY KEY (id),
    CONSTRAINT uk_guest_groups_wedding_name UNIQUE (wedding_id, name),
    CONSTRAINT fk_guest_groups_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings (id),
    INDEX       idx_guest_groups_wedding (wedding_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE wedding_tables
(
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6)  NOT NULL,
    updated_at DATETIME(6)  NOT NULL,
    version    BIGINT       NOT NULL DEFAULT 0,
    wedding_id BIGINT       NOT NULL,
    name       VARCHAR(100) NOT NULL,
    capacity   INT          NOT NULL DEFAULT 10,
    position_x DOUBLE       NOT NULL DEFAULT 0.0,
    position_y DOUBLE       NOT NULL DEFAULT 0.0,
    CONSTRAINT pk_wedding_tables PRIMARY KEY (id),
    CONSTRAINT fk_wedding_tables_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings (id),
    INDEX      idx_wedding_tables_wedding (wedding_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE guests
(
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    created_at         DATETIME(6)  NOT NULL,
    updated_at         DATETIME(6)  NOT NULL,
    version            BIGINT       NOT NULL DEFAULT 0,
    wedding_id         BIGINT       NOT NULL,
    group_id           BIGINT       NULL,
    table_id           BIGINT       NULL,
    full_name          VARCHAR(100) NOT NULL,
    phone              VARCHAR(20)  NULL,
    side               VARCHAR(20)  NOT NULL,
    note               TEXT         NULL,
    is_invitation_sent TINYINT(1)   NOT NULL DEFAULT 0,
    CONSTRAINT pk_guests PRIMARY KEY (id),
    CONSTRAINT fk_guests_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings (id),
    CONSTRAINT fk_guests_group
        FOREIGN KEY (group_id) REFERENCES guest_groups (id),
    CONSTRAINT fk_guests_table
        FOREIGN KEY (table_id) REFERENCES wedding_tables (id),
    INDEX      idx_guests_wedding (wedding_id),
    INDEX      idx_guests_group (group_id),
    INDEX      idx_guests_table (table_id),
    INDEX      idx_guests_wedding_side (wedding_id, side)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE online_invitations
(
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    created_at       DATETIME(6)   NOT NULL,
    updated_at       DATETIME(6)   NOT NULL,
    version          BIGINT        NOT NULL DEFAULT 0,
    wedding_id       BIGINT        NOT NULL,
    template_key     VARCHAR(50)   NOT NULL,
    title            VARCHAR(200)  NOT NULL,
    message          TEXT          NOT NULL,
    cover_image_url  TEXT          NULL,
    cover_image_public_id  VARCHAR(255) NULL,
    date     DATE          NULL,
    time     TIME(6)       NULL,
    location VARCHAR(255)  NULL,
    custom_data      TEXT          NULL,
    public_slug      VARCHAR(100)  NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    published_at     DATETIME(6)   NULL,
    CONSTRAINT pk_online_invitations PRIMARY KEY (id),
    CONSTRAINT uk_online_invitations_wedding UNIQUE (wedding_id),
    CONSTRAINT uk_online_invitations_public_slug UNIQUE (public_slug),
    CONSTRAINT fk_online_invitations_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings (id),
    INDEX            idx_online_invitations_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE conversations
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    wedding_id BIGINT      NOT NULL,
    user_id    BIGINT      NOT NULL,
    CONSTRAINT pk_conversations PRIMARY KEY (id),
    CONSTRAINT fk_conversations_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings (id) ON DELETE CASCADE,
    CONSTRAINT fk_conversations_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_conversations_wedding_user (wedding_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE chat_messages
(
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6) NOT NULL,
    conversation_id BIGINT      NOT NULL,
    role            VARCHAR(20) NOT NULL,
    content         TEXT        NOT NULL,
    tokens_used     INT         DEFAULT 0,
    CONSTRAINT pk_chat_messages PRIMARY KEY (id),
    CONSTRAINT fk_chat_messages_conversation
        FOREIGN KEY (conversation_id) REFERENCES conversations (id) ON DELETE CASCADE,
    INDEX idx_chat_messages_conversation (conversation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE conversation_summaries
(
    id                          BIGINT      NOT NULL AUTO_INCREMENT,
    created_at                  DATETIME(6) NOT NULL,
    updated_at                  DATETIME(6) NOT NULL,
    conversation_id             BIGINT      NOT NULL,
    summary_text                TEXT        NULL,
    summarized_up_to_message_id BIGINT      NULL,
    CONSTRAINT pk_conversation_summaries PRIMARY KEY (id),
    CONSTRAINT uk_conversation_summaries_conversation UNIQUE (conversation_id),
    CONSTRAINT fk_conversation_summaries_conversation
        FOREIGN KEY (conversation_id) REFERENCES conversations (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;