CREATE TABLE elca.media_file
(
    media_file_id       UUID PRIMARY KEY,
    bucket_name         VARCHAR(100) NOT NULL,
    object_key          VARCHAR(500) NOT NULL,
    original_file_name  VARCHAR(255) NOT NULL,
    mime_type           VARCHAR(100) NOT NULL,
    file_extension      VARCHAR(20)  NOT NULL,
    file_size           BIGINT       NOT NULL,
    checksum_sha256     VARCHAR(64)  NOT NULL,
    etag                VARCHAR(255),
    file_type           VARCHAR(30)  NOT NULL,
    media_purpose       VARCHAR(30)  NOT NULL,
    status              VARCHAR(30)  NOT NULL,
    uploaded_by_user_id UUID         NOT NULL,
    deleted_at          TIMESTAMPTZ,
    version             BIGINT       NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_media_file_bucket_object_key
        UNIQUE (bucket_name, object_key),

    CONSTRAINT fk_media_file_uploaded_by_user
        FOREIGN KEY (uploaded_by_user_id)
            REFERENCES elca.app_user (id),

    CONSTRAINT ck_media_file_size_positive
        CHECK (file_size > 0),

    CONSTRAINT ck_media_file_type
        CHECK (
            file_type IN (
                          'IMAGE',
                          'VIDEO',
                          'DOCUMENT',
                          'AUDIO'
                )
            ),

    CONSTRAINT ck_media_file_purpose
        CHECK (
            media_purpose IN (
                              'ELDER_AVATAR',
                              'AI_CHAT'
                )
            ),

    CONSTRAINT ck_media_file_status
        CHECK (
            status IN (
                       'ACTIVE',
                       'DELETED'
                )
            )
);

CREATE INDEX idx_media_file_uploader_status
    ON elca.media_file (
                        uploaded_by_user_id,
                        status
        );

CREATE INDEX idx_media_file_purpose_status
    ON elca.media_file (
                        media_purpose,
                        status
        );

CREATE INDEX idx_media_file_created_at
    ON elca.media_file (created_at);
