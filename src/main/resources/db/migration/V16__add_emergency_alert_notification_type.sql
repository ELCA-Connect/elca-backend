ALTER TABLE elca.notification
DROP CONSTRAINT IF EXISTS chk_notification_type;

ALTER TABLE elca.notification
    ADD CONSTRAINT chk_notification_type
        CHECK (
            type IN (
                     'APPOINTMENT_REMINDER',
                     'MEDICATION_REMINDER',
                     'FALL_ALERT',
                     'SOS_ALERT',
                     'DEVICE_STATUS',
                     'EMERGENCY_ALERT',
                     'SYSTEM'
                )
            );


ALTER TABLE elca.notification
DROP CONSTRAINT IF EXISTS chk_notification_source_type;

ALTER TABLE elca.notification
    ADD CONSTRAINT chk_notification_source_type
        CHECK (
            source_type IN (
                            'APPOINTMENT_REMINDER',
                            'MEDICATION_INTAKE',
                            'FALL_EVENT',
                            'SOS_EVENT',
                            'DEVICE_EVENT',
                            'EMERGENCY_ALERT',
                            'SYSTEM'
                )
            );