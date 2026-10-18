CREATE TABLE elca.appointment_reminder
(
    reminder_id UUID NOT NULL,

    appointment_id UUID NOT NULL,

    offset_minutes INTEGER NOT NULL,

    remind_at TIMESTAMPTZ NOT NULL,

    status VARCHAR(30) NOT NULL,

    triggered_at TIMESTAMPTZ NULL,

    cancelled_at TIMESTAMPTZ NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_appointment_reminder
        PRIMARY KEY (reminder_id),

    CONSTRAINT fk_appointment_reminder_appointment
        FOREIGN KEY (appointment_id)
            REFERENCES elca.medical_appointment (appointment_id),

    CONSTRAINT uk_appointment_reminder_appointment_offset
        UNIQUE (appointment_id, offset_minutes),

    CONSTRAINT chk_appointment_reminder_offset_positive
        CHECK (offset_minutes > 0),

    CONSTRAINT chk_appointment_reminder_status
        CHECK (status IN ('PENDING', 'TRIGGERED', 'CANCELLED')),

    CONSTRAINT chk_appointment_reminder_lifecycle
        CHECK (
            (
                status = 'PENDING'
                    AND triggered_at IS NULL
                    AND cancelled_at IS NULL
                )
                OR
            (
                status = 'TRIGGERED'
                    AND triggered_at IS NOT NULL
                    AND cancelled_at IS NULL
                )
                OR
            (
                status = 'CANCELLED'
                    AND triggered_at IS NULL
                    AND cancelled_at IS NOT NULL
                )
            )
);

CREATE INDEX idx_appointment_reminder_status_remind_at
    ON elca.appointment_reminder (status, remind_at);