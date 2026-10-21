CREATE TABLE elca.medication(
    medication_id      UUID                     NOT NULL,
    elder_profile_id   UUID                     NOT NULL,
    created_by_user_id UUID                     NOT NULL,

    name               VARCHAR(200)             NOT NULL,
    strength_value     NUMERIC(12, 3),
    strength_unit      VARCHAR(30),
    form               VARCHAR(50),
    purpose            VARCHAR(255),
    instructions       VARCHAR(2000),
    prescribed_by      VARCHAR(200),
    notes              VARCHAR(2000),

    status             VARCHAR(30)              NOT NULL,

    created_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    archived_at        TIMESTAMP WITH TIME ZONE,

    CONSTRAINT pk_medication
        PRIMARY KEY (medication_id),

    CONSTRAINT fk_medication_elder_profile
        FOREIGN KEY (elder_profile_id)
            REFERENCES elca.elder_profile (id),

    CONSTRAINT fk_medication_created_by_user
        FOREIGN KEY (created_by_user_id)
            REFERENCES elca.app_user (id),

    CONSTRAINT chk_medication_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'ARCHIVED')),

    CONSTRAINT chk_medication_strength
        CHECK (
            (strength_value IS NULL AND strength_unit IS NULL)
                OR
            (strength_value IS NOT NULL AND strength_unit IS NOT NULL)
            )
);

CREATE INDEX idx_medication_elder_profile_status
    ON elca.medication (elder_profile_id, status);

CREATE INDEX idx_medication_created_by_user
    ON elca.medication (created_by_user_id);