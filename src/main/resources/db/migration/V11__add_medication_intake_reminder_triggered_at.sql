ALTER TABLE elca.medication_intake
    ADD COLUMN reminder_triggered_at TIMESTAMPTZ;

CREATE INDEX idx_medication_intake_pending_reminder
    ON elca.medication_intake (scheduled_at)
    WHERE status = 'PENDING'
      AND reminder_triggered_at IS NULL;