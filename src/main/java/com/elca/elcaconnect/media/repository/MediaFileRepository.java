package com.elca.elcaconnect.media.repository;

import com.elca.elcaconnect.media.entity.MediaFile;
import com.elca.elcaconnect.media.enums.MediaPurpose;
import com.elca.elcaconnect.media.enums.MediaStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MediaFileRepository extends JpaRepository<MediaFile, UUID> {
    Optional<MediaFile> findByMediaFileIdAndStatus(UUID mediaFileId, MediaStatus status);

    List<MediaFile> findAllByUploadedBy_IdAndStatusOrderByCreatedAtDesc(UUID appUserId, MediaStatus status);

    List<MediaFile> findAllByUploadedBy_IdAndMediaPurposeAndStatusOrderByCreatedAtDesc(UUID appUserId,
                                                                                       MediaPurpose mediaPurpose,
                                                                                       MediaStatus status);

    boolean existsByBucketNameAndObjectKey(String bucketName, String objectKey);
}
