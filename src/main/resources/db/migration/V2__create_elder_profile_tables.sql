CREATE TABLE elca.elder_profile
(
    id                              UUID PRIMARY KEY,
    created_by_user_id              UUID         NOT NULL,

    full_name                       VARCHAR(150) NOT NULL,
    date_of_birth                   DATE,
    gender                          VARCHAR(50),
    phone_number                    VARCHAR(20),
    address                         TEXT,
    blood_type                      VARCHAR(20),

    height_cm                       NUMERIC(5, 2),
    weight_kg                       NUMERIC(5, 2),

    medical_history                 TEXT,
    chronic_conditions              TEXT,
    allergies                       TEXT,

    mobility_level                  VARCHAR(30),
    independence_level              VARCHAR(30),

    dietary_notes                   TEXT,
    usual_sleep_notes               TEXT,
    care_requirements               TEXT,
    behavior_notes                  TEXT,

    emergency_contact_name          VARCHAR(150),
    emergency_contact_phone         VARCHAR(20),
    emergency_contact_relationship  VARCHAR(50),

    status                          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version                         BIGINT      NOT NULL DEFAULT 0,
    created_at                      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_elder_profile_created_by
        FOREIGN KEY (created_by_user_id)
            REFERENCES elca.app_user (id)
            ON DELETE RESTRICT,

    CONSTRAINT ck_elder_profile_full_name
        CHECK (BTRIM(full_name) <> ''),

    CONSTRAINT ck_elder_profile_height
        CHECK (
            height_cm IS NULL OR
            (height_cm > 0 AND height_cm <= 300)
            ),

    CONSTRAINT ck_elder_profile_weight
        CHECK (
            weight_kg IS NULL OR
            (weight_kg > 0 AND weight_kg <= 500)
            ),

    CONSTRAINT ck_elder_profile_mobility
        CHECK (
            mobility_level IS NULL OR
            mobility_level IN (
                               'INDEPENDENT',
                               'NEEDS_ASSISTANCE',
                               'WHEELCHAIR',
                               'BEDRIDDEN'
                )
            ),

    CONSTRAINT ck_elder_profile_independence
        CHECK (
            independence_level IS NULL OR
            independence_level IN (
                                   'INDEPENDENT',
                                   'PARTIALLY_DEPENDENT',
                                   'FULLY_DEPENDENT'
                )
            ),

    CONSTRAINT ck_elder_profile_status
        CHECK (status IN ('ACTIVE', 'ARCHIVED'))
);


CREATE TABLE elca.elder_profile_member
(
    id                  UUID PRIMARY KEY,
    elder_profile_id    UUID        NOT NULL,
    app_user_id         UUID        NOT NULL,
    added_by_user_id    UUID,

    member_role         VARCHAR(20) NOT NULL,
    relationship_type   VARCHAR(50),
    status              VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    revoked_at          TIMESTAMPTZ,
    version             BIGINT      NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_elder_member_profile
        FOREIGN KEY (elder_profile_id)
            REFERENCES elca.elder_profile (id)
            ON DELETE CASCADE,

    CONSTRAINT fk_elder_member_user
        FOREIGN KEY (app_user_id)
            REFERENCES elca.app_user (id)
            ON DELETE RESTRICT,

    CONSTRAINT fk_elder_member_added_by
        FOREIGN KEY (added_by_user_id)
            REFERENCES elca.app_user (id)
            ON DELETE SET NULL,

    CONSTRAINT uk_elder_profile_member
        UNIQUE (elder_profile_id, app_user_id),

    CONSTRAINT ck_elder_member_role
        CHECK (member_role IN ('OWNER', 'EDITOR', 'VIEWER')),

    CONSTRAINT ck_elder_member_status
        CHECK (status IN ('ACTIVE', 'REVOKED')),

    CONSTRAINT ck_elder_member_revoked_at
        CHECK (
            (status = 'ACTIVE' AND revoked_at IS NULL)
                OR
            (status = 'REVOKED' AND revoked_at IS NOT NULL)
            )
);