CREATE TABLE elca.medication_schedule
(
    schedule_id        UUID                     NOT NULL,
    medication_id      UUID                     NOT NULL,
    created_by_user_id UUID                     NOT NULL,

    dose_amount        NUMERIC(10, 2)           NOT NULL,
    dose_unit          VARCHAR(30)              NOT NULL,
    scheduled_time     TIME WITHOUT TIME ZONE   NOT NULL,

    recurrence_type    VARCHAR(20)              NOT NULL,
    start_date         DATE                     NOT NULL,
    end_date           DATE,
    zone_id            VARCHAR(50)              NOT NULL,

    status             VARCHAR(20)              NOT NULL,

    created_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    archived_at        TIMESTAMP WITH TIME ZONE,

    CONSTRAINT pk_medication_schedule
        PRIMARY KEY (schedule_id),

    CONSTRAINT fk_med_schedule_medication
        FOREIGN KEY (medication_id)
            REFERENCES elca.medication (medication_id),

    CONSTRAINT fk_med_schedule_created_by_user
        FOREIGN KEY (created_by_user_id)
            REFERENCES elca.app_user (id),

    CONSTRAINT chk_med_schedule_dose_amount
        CHECK (dose_amount > 0),

    CONSTRAINT chk_med_schedule_recurrence
        CHECK (recurrence_type IN ('DAILY', 'WEEKLY')),

    CONSTRAINT chk_med_schedule_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'ARCHIVED')),

    CONSTRAINT chk_med_schedule_date_range
        CHECK (end_date IS NULL OR end_date >= start_date)
);

CREATE TABLE elca.medication_schedule_day
(
    schedule_id UUID        NOT NULL,
    day_of_week VARCHAR(10) NOT NULL,

    CONSTRAINT pk_medication_schedule_day
        PRIMARY KEY (schedule_id, day_of_week),

    CONSTRAINT fk_med_schedule_day_schedule
        FOREIGN KEY (schedule_id)
            REFERENCES elca.medication_schedule (schedule_id)
            ON DELETE CASCADE,

    CONSTRAINT chk_med_schedule_day
        CHECK (
            day_of_week IN (
                            'MONDAY',
                            'TUESDAY',
                            'WEDNESDAY',
                            'THURSDAY',
                            'FRIDAY',
                            'SATURDAY',
                            'SUNDAY'
                )
            )
);

CREATE INDEX idx_med_schedule_medication_status
    ON elca.medication_schedule (medication_id, status);

CREATE INDEX idx_med_schedule_status_time
    ON elca.medication_schedule (status, scheduled_time);

CREATE INDEX idx_med_schedule_day_weekday
    ON elca.medication_schedule_day (day_of_week, schedule_id);