CREATE TABLE elca.app_user
(
    id                 UUID         NOT NULL DEFAULT gen_random_uuid(),
    keycloak_subject   VARCHAR(255) NOT NULL,
    email              VARCHAR(320),
    first_name         VARCHAR(100),
    last_name          VARCHAR(100),
    phone_number       VARCHAR(20),
    status             VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    version            BIGINT       NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_app_user
        PRIMARY KEY (id),

    CONSTRAINT uk_app_user_keycloak_subject
        UNIQUE (keycloak_subject),

    CONSTRAINT chk_app_user_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'BLOCKED'))
);

CREATE UNIQUE INDEX uk_app_user_email_ci
    ON elca.app_user (LOWER(email))
    WHERE email IS NOT NULL;