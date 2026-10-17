CREATE TABLE elca.medication_intake
(
    intake_id           UUID                     NOT NULL,
    schedule_id         UUID                     NOT NULL,

    scheduled_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    zone_id             VARCHAR(50)              NOT NULL,

    dose_amount         NUMERIC(10, 2)           NOT NULL,
    dose_unit           VARCHAR(30)              NOT NULL,

    status              VARCHAR(20)              NOT NULL,

    taken_at            TIMESTAMP WITH TIME ZONE,
    resolved_at         TIMESTAMP WITH TIME ZONE,
    resolved_by_user_id UUID,
    resolution_source   VARCHAR(30),

    notes               VARCHAR(1000),

    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_medication_intake PRIMARY KEY (intake_id),

    CONSTRAINT fk_med_intake_schedule FOREIGN KEY (schedule_id)
            REFERENCES elca.medication_schedule (schedule_id),

    CONSTRAINT fk_med_intake_resolved_by_user FOREIGN KEY (resolved_by_user_id)
            REFERENCES elca.app_user (id),

    CONSTRAINT uk_med_intake_schedule_time UNIQUE (schedule_id, scheduled_at),

    CONSTRAINT chk_med_intake_dose_amount CHECK (dose_amount > 0),

    CONSTRAINT chk_med_intake_status
        CHECK (status IN ('PENDING', 'TAKEN', 'MISSED','SKIPPED', 'CANCELLED')),

    CONSTRAINT chk_med_intake_resolution_source
        CHECK (resolution_source IS NULL
                OR resolution_source IN ('FAMILY_MEMBER', 'DEVICE', 'SYSTEM')),

    CONSTRAINT chk_med_intake_taken_at
        CHECK ((status = 'TAKEN'AND taken_at IS NOT NULL) OR
            (status <> 'TAKEN' AND taken_at IS NULL)),

    CONSTRAINT chk_med_intake_resolution
        CHECK (
            (
                status = 'PENDING'
                    AND resolved_at IS NULL
                    AND resolved_by_user_id IS NULL
                    AND resolution_source IS NULL
                )
                OR
            (
                status IN ('TAKEN', 'MISSED', 'SKIPPED', 'CANCELLED')
                    AND resolved_at IS NOT NULL
                    AND resolution_source IS NOT NULL
                )
            ),


    CONSTRAINT chk_med_intake_family_member
        CHECK (
            resolution_source <> 'FAMILY_MEMBER'
                OR resolved_by_user_id IS NOT NULL
            )
);

CREATE INDEX idx_med_intake_status_scheduled
    ON elca.medication_intake (status, scheduled_at);

CREATE INDEX idx_med_intake_resolved_by_user
    ON elca.medication_intake (resolved_by_user_id);