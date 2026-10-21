
CREATE TABLE elca.notification
(
    notification_id UUID NOT NULL,

    elder_profile_id UUID NULL,

    type VARCHAR(50) NOT NULL,

    severity VARCHAR(30) NOT NULL,

    source_type VARCHAR(50) NOT NULL,

    source_id UUID NULL,

    deduplication_key VARCHAR(255) NOT NULL,

    title VARCHAR(200) NOT NULL,

    body VARCHAR(2000) NOT NULL,

    data JSONB NOT NULL DEFAULT '{}'::jsonb,

    occurred_at TIMESTAMPTZ NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_notification
        PRIMARY KEY (notification_id),

    CONSTRAINT fk_notification_elder_profile
        FOREIGN KEY (elder_profile_id)
            REFERENCES elca.elder_profile (id),

    CONSTRAINT uk_notification_deduplication_key
        UNIQUE (deduplication_key),

    CONSTRAINT chk_notification_type
        CHECK (
            type IN (
                     'APPOINTMENT_REMINDER',
                     'MEDICATION_REMINDER',
                     'FALL_ALERT',
                     'SOS_ALERT',
                     'DEVICE_STATUS',
                     'SYSTEM'
                )
            ),

    CONSTRAINT chk_notification_severity
        CHECK (
            severity IN (
                         'INFO',
                         'WARNING',
                         'CRITICAL'
                )
            ),

    CONSTRAINT chk_notification_source_type
        CHECK (
            source_type IN (
                            'APPOINTMENT_REMINDER',
                            'MEDICATION_INTAKE',
                            'FALL_EVENT',
                            'SOS_EVENT',
                            'DEVICE_EVENT',
                            'SYSTEM'
                )
            )
);

CREATE INDEX idx_notification_elder_created
    ON elca.notification (
                          elder_profile_id,
                          created_at DESC
        );

CREATE INDEX idx_notification_type_occurred
    ON elca.notification (
                          type,
                          occurred_at DESC
        );


CREATE TABLE elca.notification_delivery
(
    delivery_id UUID NOT NULL,

    notification_id UUID NOT NULL,

    recipient_user_id UUID NOT NULL,

    channel VARCHAR(20) NOT NULL,

    status VARCHAR(20) NOT NULL,

    attempt_count INTEGER NOT NULL DEFAULT 0,

    next_attempt_at TIMESTAMPTZ NULL,

    sent_at TIMESTAMPTZ NULL,

    failed_at TIMESTAMPTZ NULL,

    failure_code VARCHAR(100) NULL,

    failure_message VARCHAR(1000) NULL,

    read_at TIMESTAMPTZ NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_notification_delivery
        PRIMARY KEY (delivery_id),

    CONSTRAINT fk_delivery_notification
        FOREIGN KEY (notification_id)
            REFERENCES elca.notification (notification_id),

    CONSTRAINT fk_delivery_recipient
        FOREIGN KEY (recipient_user_id)
            REFERENCES elca.app_user (id),

    CONSTRAINT uk_notification_delivery_recipient_channel
        UNIQUE (
                notification_id,
                recipient_user_id,
                channel
            ),

    CONSTRAINT chk_notification_delivery_channel
        CHECK (
            channel IN (
                        'IN_APP',
                        'PUSH'
                )
            ),

    CONSTRAINT chk_notification_delivery_status
        CHECK (
            status IN (
                       'PENDING',
                       'SENT',
                       'FAILED',
                       'SKIPPED'
                )
            ),

    CONSTRAINT chk_notification_delivery_attempt_count
        CHECK (attempt_count >= 0),

    CONSTRAINT chk_notification_delivery_read_channel
        CHECK (
            read_at IS NULL
                OR channel = 'IN_APP'
            ),

    CONSTRAINT chk_notification_delivery_lifecycle
        CHECK (
            (
                status = 'PENDING'
                    AND sent_at IS NULL
                    AND failed_at IS NULL
                )
                OR
            (
                status = 'SENT'
                    AND sent_at IS NOT NULL
                    AND failed_at IS NULL
                )
                OR
            (
                status = 'FAILED'
                    AND sent_at IS NULL
                    AND failed_at IS NOT NULL
                )
                OR
            (
                status = 'SKIPPED'
                    AND sent_at IS NULL
                )
            )
);

CREATE INDEX idx_delivery_recipient_channel_created
    ON elca.notification_delivery (
                                   recipient_user_id,
                                   channel,
                                   created_at DESC
        );

CREATE INDEX idx_delivery_channel_status_retry
    ON elca.notification_delivery (
                                   channel,
                                   status,
                                   next_attempt_at
        );


CREATE TABLE elca.push_subscription
(
    subscription_id UUID NOT NULL,

    app_user_id UUID NOT NULL,

    fcm_token VARCHAR(2048) NOT NULL,

    device_id VARCHAR(255) NOT NULL,

    device_name VARCHAR(200) NULL,

    platform VARCHAR(20) NOT NULL,

    app_version VARCHAR(50) NULL,

    status VARCHAR(20) NOT NULL,

    last_seen_at TIMESTAMPTZ NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_push_subscription
        PRIMARY KEY (subscription_id),

    CONSTRAINT fk_push_subscription_app_user
        FOREIGN KEY (app_user_id)
            REFERENCES elca.app_user (id),

    CONSTRAINT uk_push_subscription_fcm_token
        UNIQUE (fcm_token),

    CONSTRAINT uk_push_subscription_user_device
        UNIQUE (
                app_user_id,
                device_id
            ),

    CONSTRAINT chk_push_subscription_platform
        CHECK (
            platform IN (
                         'ANDROID',
                         'IOS',
                         'WEB'
                )
            ),

    CONSTRAINT chk_push_subscription_status
        CHECK (
            status IN (
                       'ACTIVE',
                       'INACTIVE'
                )
            )
);

CREATE INDEX idx_push_subscription_user_status
    ON elca.push_subscription (
                               app_user_id,
                               status
        );