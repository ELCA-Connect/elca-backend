CREATE TABLE elca.health_measurement
(
    measurement_id UUID        NOT NULL,
    sample_id      UUID        NOT NULL,

    device_id       UUID        NOT NULL,
    elder_profile_id UUID       NOT NULL,

    heart_rate_bpm SMALLINT    NOT NULL,
    spo2_percent   SMALLINT    NOT NULL,

    measured_at    TIMESTAMPTZ NOT NULL,
    received_at    TIMESTAMPTZ NOT NULL,

    device_uptime_ms BIGINT    NOT NULL,

    created_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_health_measurement
        PRIMARY KEY (measurement_id),

    CONSTRAINT uk_health_measurement_device_sample
        UNIQUE (device_id, sample_id),

    CONSTRAINT fk_health_measurement_device
        FOREIGN KEY (device_id)
            REFERENCES elca.wearable_device (device_id),

    CONSTRAINT fk_health_measurement_elder_profile
        FOREIGN KEY (elder_profile_id)
            REFERENCES elca.elder_profile (id),

    CONSTRAINT chk_health_measurement_heart_rate
        CHECK (
            heart_rate_bpm BETWEEN 30 AND 240
            ),

    CONSTRAINT chk_health_measurement_spo2
        CHECK (
            spo2_percent BETWEEN 50 AND 100
            ),

    CONSTRAINT chk_health_measurement_uptime
        CHECK (
            device_uptime_ms >= 0
            )
);

CREATE INDEX idx_health_measurement_elder_measured
    ON elca.health_measurement (
                                elder_profile_id,
                                measured_at DESC
        );

CREATE INDEX idx_health_measurement_device_measured
    ON elca.health_measurement (
                                device_id,
                                measured_at DESC
        );