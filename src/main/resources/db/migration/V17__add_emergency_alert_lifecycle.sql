ALTER TABLE elca.emergency_alert
    ADD COLUMN acknowledged_by_user_id UUID,
    ADD COLUMN acknowledged_at TIMESTAMPTZ,
    ADD COLUMN closed_by_user_id UUID,
    ADD COLUMN closed_at TIMESTAMPTZ,
    ADD COLUMN resolution_note VARCHAR(1000);


ALTER TABLE elca.emergency_alert
    ADD CONSTRAINT fk_emergency_alert_acknowledged_by
        FOREIGN KEY (acknowledged_by_user_id)
            REFERENCES elca.app_user (id);

ALTER TABLE elca.emergency_alert
    ADD CONSTRAINT fk_emergency_alert_closed_by
        FOREIGN KEY (closed_by_user_id)
            REFERENCES elca.app_user (id);


ALTER TABLE elca.emergency_alert
    ADD CONSTRAINT chk_emergency_alert_acknowledgement_pair
        CHECK (
            (acknowledged_at IS NULL AND acknowledged_by_user_id IS NULL)
                OR
            (acknowledged_at IS NOT NULL AND acknowledged_by_user_id IS NOT NULL)
            );

ALTER TABLE elca.emergency_alert
    ADD CONSTRAINT chk_emergency_alert_closing_pair
        CHECK (
            (closed_at IS NULL AND closed_by_user_id IS NULL)
                OR
            (closed_at IS NOT NULL AND closed_by_user_id IS NOT NULL)
            );


ALTER TABLE elca.emergency_alert
    ADD CONSTRAINT chk_emergency_alert_lifecycle
        CHECK (
            (
                status = 'ACTIVE'
                    AND acknowledged_at IS NULL
                    AND closed_at IS NULL
                )
                OR
            (
                status = 'ACKNOWLEDGED'
                    AND acknowledged_at IS NOT NULL
                    AND closed_at IS NULL
                )
                OR
            (
                status IN ('RESOLVED', 'DISMISSED')
                    AND closed_at IS NOT NULL
                )
            );


CREATE INDEX IF NOT EXISTS idx_emergency_alert_elder_status_received
    ON elca.emergency_alert (
    elder_profile_id,
    status,
    received_at DESC
    );

CREATE INDEX IF NOT EXISTS idx_emergency_alert_device_received
    ON elca.emergency_alert (
    device_id,
    received_at DESC
    );