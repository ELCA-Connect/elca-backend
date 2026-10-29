ALTER TABLE elca.elder_profile
    ADD COLUMN avatar_media_file_id UUID;

ALTER TABLE elca.elder_profile
    ADD CONSTRAINT fk_elder_profile_avatar_media
        FOREIGN KEY (avatar_media_file_id)
            REFERENCES elca.media_file (media_file_id)
            ON DELETE SET NULL;

ALTER TABLE elca.elder_profile
    ADD CONSTRAINT uk_elder_profile_avatar_media
        UNIQUE (avatar_media_file_id);

CREATE INDEX idx_elder_profile_avatar_media
    ON elca.elder_profile (avatar_media_file_id);