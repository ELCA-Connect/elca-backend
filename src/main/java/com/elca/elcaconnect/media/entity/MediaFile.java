package com.elca.elcaconnect.media.entity;

import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.media.enums.MediaFileType;
import com.elca.elcaconnect.media.enums.MediaPurpose;
import com.elca.elcaconnect.media.enums.MediaStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(
        name = "media_file",
        schema = "elca",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_media_file_bucket_object_key",
                        columnNames = {"bucket_name", "object_key"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_media_file_uploader_status",
                        columnList = "uploaded_by_user_id, status"
                ),
                @Index(
                        name = "idx_media_file_purpose_status",
                        columnList = "media_purpose, status"
                ),
                @Index(
                        name = "idx_media_file_created_at",
                        columnList = "created_at"
                )
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MediaFile {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "media_file_id", nullable = false, updatable = false)
    UUID mediaFileId;

    @Column(name = "bucket_name", nullable = false, updatable = false, length = 100)
    String bucketName;

    @Column(name = "object_key", nullable = false, updatable = false, length = 500)
    String objectKey;

    @Column(name = "original_file_name", nullable = false, updatable = false, length = 255)
    String originalFileName;

    @Column(name = "mime_type", nullable = false, updatable = false, length = 100)
    String mimeType;

    @Column(name = "file_extension", nullable = false, updatable = false, length = 20)
    String fileExtension;

    @Column(name = "file_size", nullable = false, updatable = false)
    Long fileSize;

    @Column(name = "checksum_sha256", nullable = false, updatable = false, length = 64)
    String checksumSha256;

    @Column(name = "etag", updatable = false, length = 255)
    String etag;

    @Enumerated(EnumType.STRING)
    @Column(name = "file_type", nullable = false, updatable = false, length = 30)
    MediaFileType fileType;

    @Enumerated(EnumType.STRING)
    @Column(name = "media_purpose", nullable = false, updatable = false, length = 30)
    MediaPurpose mediaPurpose;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    MediaStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by_user_id", nullable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_media_file_uploaded_by_user"))
    AppUser uploadedBy;

    @Column(name = "deleted_at")
    Instant deletedAt;

    @Version
    @Column(name = "version", nullable = false)
    Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    public static MediaFile create(
            String bucketName,
            String objectKey,
            String originalFileName,
            String mimeType,
            String fileExtension,
            long fileSize,
            String checksumSha256,
            String etag,
            MediaFileType fileType,
            MediaPurpose mediaPurpose,
            AppUser uploadedBy
    ) {
        MediaFile mediaFile = new MediaFile();

        mediaFile.bucketName = bucketName;
        mediaFile.objectKey = objectKey;
        mediaFile.originalFileName = originalFileName;
        mediaFile.mimeType = mimeType;
        mediaFile.fileExtension = fileExtension;
        mediaFile.fileSize = fileSize;
        mediaFile.checksumSha256 = checksumSha256;
        mediaFile.etag = etag;
        mediaFile.fileType = fileType;
        mediaFile.mediaPurpose = mediaPurpose;
        mediaFile.uploadedBy = uploadedBy;
        mediaFile.status = MediaStatus.ACTIVE;

        return mediaFile;
    }

    public boolean isDeleted() {
        return status == MediaStatus.DELETED;
    }

    public void markDeleted() {
        status = MediaStatus.DELETED;
        deletedAt = Instant.now();
    }
}
