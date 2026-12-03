CREATE TABLE elca.wearable_device
(
    device_id          UUID         NOT NULL,
    elder_profile_id   UUID         NOT NULL,
    hardware_uid       VARCHAR(64)  NOT NULL,
    display_name       VARCHAR(100) NOT NULL,
    credential_hash    VARCHAR(64)  NOT NULL,
    credential_version INTEGER      NOT NULL DEFAULT 1,
    status             VARCHAR(30)  NOT NULL,
    firmware_version   VARCHAR(50),
    last_seen_at       TIMESTAMPTZ,
    activated_at       TIMESTAMPTZ,
    revoked_at         TIMESTAMPTZ,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_wearable_device
        PRIMARY KEY (device_id),

    CONSTRAINT uk_wearable_device_hardware_uid
        UNIQUE (hardware_uid),

    CONSTRAINT fk_wearable_device_elder_profile
        FOREIGN KEY (elder_profile_id)
            REFERENCES elca.elder_profile (id),

    CONSTRAINT ck_wearable_device_status
        CHECK (status IN (
                          'PENDING_ACTIVATION',
                          'ACTIVE',
                          'INACTIVE',
                          'REVOKED'
            )),

    CONSTRAINT ck_wearable_device_credential_version
        CHECK (credential_version > 0)
);

CREATE INDEX idx_wearable_device_elder_status
    ON elca.wearable_device (elder_profile_id, status);


CREATE TABLE elca.emergency_alert
(
    alert_id                   UUID        NOT NULL,
    event_id                   UUID        NOT NULL,
    device_id                  UUID        NOT NULL,
    elder_profile_id           UUID        NOT NULL,
    event_type                 VARCHAR(30) NOT NULL,
    reason                     VARCHAR(80) NOT NULL,
    status                     VARCHAR(30) NOT NULL,
    device_worn                BOOLEAN     NOT NULL,
    last_heart_rate            INTEGER,
    last_spo2                  INTEGER,
    health_data_age_ms         BIGINT,
    peak_acceleration_g        NUMERIC(6, 2),
    orientation_change_degrees NUMERIC(5, 1),
    post_impact_stillness_ms   BIGINT,
    device_uptime_ms           BIGINT      NOT NULL,
    received_at                TIMESTAMPTZ NOT NULL,
    created_at                 TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_emergency_alert
        PRIMARY KEY (alert_id),

    CONSTRAINT uk_emergency_alert_device_event
        UNIQUE (device_id, event_id),

    CONSTRAINT fk_emergency_alert_device
        FOREIGN KEY (device_id)
            REFERENCES elca.wearable_device (device_id),

    CONSTRAINT fk_emergency_alert_elder_profile
        FOREIGN KEY (elder_profile_id)
            REFERENCES elca.elder_profile (id),

    CONSTRAINT ck_emergency_alert_type
        CHECK (event_type IN (
                              'FALL_DETECTED',
                              'MANUAL_SOS'
            )),

    CONSTRAINT ck_emergency_alert_status
        CHECK (status IN (
                          'ACTIVE',
                          'ACKNOWLEDGED',
                          'RESOLVED',
                          'DISMISSED'
            )),

    CONSTRAINT ck_emergency_alert_heart_rate
        CHECK (
            last_heart_rate IS NULL
                OR last_heart_rate BETWEEN 20 AND 250
            ),

    CONSTRAINT ck_emergency_alert_spo2
        CHECK (
            last_spo2 IS NULL
                OR last_spo2 BETWEEN 0 AND 100
            ),

    CONSTRAINT ck_emergency_alert_health_age
        CHECK (
            health_data_age_ms IS NULL
                OR health_data_age_ms >= 0
            ),

    CONSTRAINT ck_emergency_alert_peak_acceleration
        CHECK (
            peak_acceleration_g IS NULL
                OR peak_acceleration_g >= 0
            ),

    CONSTRAINT ck_emergency_alert_orientation
        CHECK (
            orientation_change_degrees IS NULL
                OR orientation_change_degrees BETWEEN 0 AND 180
            ),

    CONSTRAINT ck_emergency_alert_stillness
        CHECK (
            post_impact_stillness_ms IS NULL
                OR post_impact_stillness_ms >= 0
            ),

    CONSTRAINT ck_emergency_alert_uptime
        CHECK (device_uptime_ms >= 0)
);

CREATE INDEX idx_emergency_alert_elder_status
    ON elca.emergency_alert (elder_profile_id, status);

CREATE INDEX idx_emergency_alert_received_at
    ON elca.emergency_alert (received_at DESC);