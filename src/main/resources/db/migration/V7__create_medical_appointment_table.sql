CREATE TABLE elca.medical_appointment
(
    appointment_id             UUID         NOT NULL,
    elder_profile_id           UUID         NOT NULL,
    created_by_user_id         UUID         NOT NULL,

    title                      VARCHAR(150) NOT NULL,
    appointment_type           VARCHAR(100),
    reason                     VARCHAR(500),

    doctor_name                VARCHAR(150),
    specialty                  VARCHAR(150),

    facility_name              VARCHAR(200),
    facility_address           VARCHAR(500),
    facility_phone             VARCHAR(20),

    appointment_at             TIMESTAMPTZ  NOT NULL,
    zone_id                    VARCHAR(50)  NOT NULL,
    estimated_duration_minutes INTEGER,

    notes                      VARCHAR(2000),

    status                     VARCHAR(30)  NOT NULL,

    completed_at               TIMESTAMPTZ,
    cancelled_at               TIMESTAMPTZ,
    cancellation_reason        VARCHAR(500),

    created_at                 TIMESTAMPTZ  NOT NULL,
    updated_at                 TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_medical_appointment
        PRIMARY KEY (appointment_id),

    CONSTRAINT fk_medical_appointment_elder_profile
        FOREIGN KEY (elder_profile_id)
            REFERENCES elder_profile(id),

    CONSTRAINT fk_medical_appointment_created_by
        FOREIGN KEY (created_by_user_id)
            REFERENCES elca.app_user (id),

    CONSTRAINT chk_medical_appointment_status
        CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED')),

    CONSTRAINT chk_medical_appointment_duration
        CHECK (estimated_duration_minutes IS NULL
                OR estimated_duration_minutes BETWEEN 5 AND 1440),

    CONSTRAINT chk_medical_appointment_state
        CHECK (
            (
                status = 'SCHEDULED'
                    AND completed_at IS NULL
                    AND cancelled_at IS NULL
                    AND cancellation_reason IS NULL
                )
                OR
            (
                status = 'COMPLETED'
                    AND completed_at IS NOT NULL
                    AND cancelled_at IS NULL
                    AND cancellation_reason IS NULL
                )
                OR
            (
                status = 'CANCELLED'
                    AND completed_at IS NULL
                    AND cancelled_at IS NOT NULL
                )
            )
);

CREATE INDEX idx_medical_appointment_elder_time
    ON elca.medical_appointment (elder_profile_id, appointment_at);

CREATE INDEX idx_medical_appointment_elder_status_time
    ON elca.medical_appointment (elder_profile_id, status, appointment_at);

CREATE INDEX idx_medical_appointment_created_by
    ON elca.medical_appointment (created_by_user_id);