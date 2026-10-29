CREATE TABLE elca.ai_conversation
(
    conversation_id UUID         NOT NULL,
    app_user_id     UUID         NOT NULL,
    title           VARCHAR(200) NOT NULL,
    status          VARCHAR(30)  NOT NULL,
    last_message_at TIMESTAMPTZ,
    version         BIGINT       NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ  NOT NULL,
    updated_at      TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_ai_conversation
        PRIMARY KEY (conversation_id),

    CONSTRAINT fk_ai_conversation_app_user
        FOREIGN KEY (app_user_id)
            REFERENCES elca.app_user (id),

    CONSTRAINT ck_ai_conversation_status
        CHECK (status IN ('ACTIVE', 'ARCHIVED'))
);

CREATE INDEX idx_ai_conversation_user_status
    ON elca.ai_conversation (app_user_id, status);

CREATE INDEX idx_ai_conversation_last_message
    ON elca.ai_conversation (last_message_at DESC);


CREATE TABLE elca.ai_message
(
    message_id        UUID        NOT NULL,
    conversation_id   UUID        NOT NULL,
    message_role      VARCHAR(30) NOT NULL,
    content           TEXT,
    status            VARCHAR(30) NOT NULL,
    sequence_number   BIGINT      NOT NULL,
    client_message_id UUID,
    model_name        VARCHAR(100),
    prompt_version    VARCHAR(50),
    input_tokens      INTEGER,
    output_tokens     INTEGER,
    error_code        VARCHAR(100),
    version           BIGINT      NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ NOT NULL,
    updated_at        TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_ai_message
        PRIMARY KEY (message_id),

    CONSTRAINT fk_ai_message_conversation
        FOREIGN KEY (conversation_id)
            REFERENCES elca.ai_conversation (conversation_id),

    CONSTRAINT uk_ai_message_conversation_sequence
        UNIQUE (conversation_id, sequence_number),

    CONSTRAINT uk_ai_message_client_message
        UNIQUE (conversation_id, client_message_id),

    CONSTRAINT ck_ai_message_role
        CHECK (message_role IN ('USER', 'ASSISTANT')),

    CONSTRAINT ck_ai_message_status
        CHECK (status IN (
                          'PROCESSING',
                          'COMPLETED',
                          'FAILED'
            )),

    CONSTRAINT ck_ai_message_sequence
        CHECK (sequence_number >= 1),

    CONSTRAINT ck_ai_message_input_tokens
        CHECK (input_tokens IS NULL OR input_tokens >= 0),

    CONSTRAINT ck_ai_message_output_tokens
        CHECK (output_tokens IS NULL OR output_tokens >= 0)
);

CREATE INDEX idx_ai_message_conversation_created
    ON elca.ai_message (conversation_id, created_at);

CREATE INDEX idx_ai_message_status
    ON elca.ai_message (status);


CREATE TABLE elca.ai_message_attachment
(
    attachment_id UUID        NOT NULL,
    message_id    UUID        NOT NULL,
    media_file_id UUID        NOT NULL,
    display_order INTEGER     NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_ai_message_attachment
        PRIMARY KEY (attachment_id),

    CONSTRAINT fk_ai_message_attachment_message
        FOREIGN KEY (message_id)
            REFERENCES elca.ai_message (message_id),

    CONSTRAINT fk_ai_message_attachment_media
        FOREIGN KEY (media_file_id)
            REFERENCES elca.media_file (media_file_id),

    CONSTRAINT uk_ai_message_attachment_media
        UNIQUE (media_file_id),

    CONSTRAINT uk_ai_message_attachment_order
        UNIQUE (message_id, display_order),

    CONSTRAINT ck_ai_message_attachment_order
        CHECK (display_order >= 0)
);

CREATE INDEX idx_ai_message_attachment_message
    ON elca.ai_message_attachment (message_id);