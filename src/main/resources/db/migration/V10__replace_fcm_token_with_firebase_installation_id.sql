ALTER TABLE elca.push_subscription
DROP CONSTRAINT uk_push_subscription_fcm_token;

ALTER TABLE elca.push_subscription
    RENAME COLUMN fcm_token
    TO firebase_installation_id;

ALTER TABLE elca.push_subscription
ALTER COLUMN firebase_installation_id
        TYPE VARCHAR(255);

ALTER TABLE elca.push_subscription
    ADD CONSTRAINT uk_push_subscription_firebase_installation
        UNIQUE (firebase_installation_id);