package com.elca.elcaconnect.media.service.impl;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.config.R2Properties;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.media.entity.MediaFile;
import com.elca.elcaconnect.media.enums.MediaFileType;
import com.elca.elcaconnect.media.enums.MediaPurpose;
import com.elca.elcaconnect.media.enums.MediaStatus;
import com.elca.elcaconnect.media.error.MediaErrorCode;
import com.elca.elcaconnect.media.repository.MediaFileRepository;
import com.elca.elcaconnect.media.service.MediaFileService;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class MediaFileServiceImpl implements MediaFileService {
    static long MAX_IMAGE_SIZE = 5L * 1024 * 1024;

    S3Client r2S3Client;
    S3Presigner r2Presigner;
    R2Properties r2Properties;

    MediaFileRepository mediaFileRepository;
    CurrentAppUserProvider currentAppUserProvider;


    @Override
    @Transactional
    public MediaFile uploadElderAvatar(UUID elderProfileId, MultipartFile file) {
        if (elderProfileId == null) {
            throw new BusinessException(MediaErrorCode.MEDIA_FILE_UPLOAD_FAILED);
        }

        String detectedMimeType = validateAndDetectImage(file);
        String extension = extensionFromMimeType(detectedMimeType);

        String objectKey = "elder-avatars/%s/%s.%s".formatted(elderProfileId, UUID.randomUUID(), extension);

        return uploadImage(file, objectKey, detectedMimeType, extension, MediaPurpose.ELDER_AVATAR);
    }

    @Override
    @Transactional
    public MediaFile uploadAiChatAttachment(UUID conversationId, MultipartFile file) {
        if (conversationId == null) {
            throw new BusinessException(MediaErrorCode.MEDIA_FILE_UPLOAD_FAILED);
        }

        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        String detectedMimeType = validateAndDetectImage(file);
        String extension = extensionFromMimeType(detectedMimeType);

        String objectKey = "ai-chat/%s/%s/%s.%s".formatted(currentUser.getId(), conversationId, UUID.randomUUID(), extension);
        return uploadImage(file, objectKey, detectedMimeType, extension, MediaPurpose.AI_CHAT);
    }

    @Override
    @Transactional(readOnly = true)
    public String createReadUrl(UUID mediaFileId) {
        MediaFile mediaFile = requireActiveMediaFile(mediaFileId);

        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                            .bucket(mediaFile.getBucketName())
                            .key(mediaFile.getObjectKey())
                            .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                            .signatureDuration(r2Properties.signedUrlDuration())
                            .getObjectRequest(getObjectRequest)
                            .build();

            return r2Presigner
                    .presignGetObject(presignRequest)
                    .url()
                    .toString();

        } catch (SdkException exception) {
            log.error("Could not create R2 read URL. mediaFileId={}, key={}", mediaFileId,
                    mediaFile.getObjectKey(), exception);

            throw new BusinessException(MediaErrorCode.MEDIA_FILE_URL_GENERATION_FAILED);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete(UUID mediaFileId) {
        MediaFile mediaFile = mediaFileRepository.findById(mediaFileId)
                .orElseThrow(() -> new BusinessException(MediaErrorCode.MEDIA_FILE_NOT_FOUND));

        if (mediaFile.getStatus() == MediaStatus.DELETED) {
            return;
        }

        safeDeleteObject(mediaFile.getBucketName(), mediaFile.getObjectKey());
        mediaFile.markDeleted();
        mediaFileRepository.saveAndFlush(mediaFile);
    }

    private MediaFile uploadImage(MultipartFile file, String objectKey, String mimeType, String extension,
                                  MediaPurpose mediaPurpose) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        String bucketName = r2Properties.bucket();

        String originalFileName = normalizeOriginalFilename(file.getOriginalFilename());
        String checksum = calculateSha256(file);

        try {
            byte[] fileBytes = file.getBytes();

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(objectKey)
                            .contentType(mimeType)
                            .contentLength((long) fileBytes.length)
                            .build();

            PutObjectResponse uploadResponse = r2S3Client.putObject(putObjectRequest, RequestBody.fromBytes(fileBytes));
            registerRollbackCleanup(bucketName, objectKey);

            MediaFile mediaFile = MediaFile.create(
                    bucketName,
                    objectKey,
                    originalFileName,
                    mimeType,
                    extension,
                    (long) fileBytes.length,
                    checksum,
                    uploadResponse.eTag(),
                    MediaFileType.IMAGE,
                    mediaPurpose,
                    currentUser
            );

            return mediaFileRepository.saveAndFlush(mediaFile);

        } catch (IOException | SdkException exception) {
            safeDeleteObject(bucketName, objectKey);
            log.error("Could not upload image to R2. bucket={}, key={}", bucketName, objectKey, exception);
            throw new BusinessException(MediaErrorCode.MEDIA_FILE_UPLOAD_FAILED);
        }
    }

    private MediaFile requireActiveMediaFile(UUID mediaFileId) {
        if (mediaFileId == null) {
            throw new BusinessException(MediaErrorCode.MEDIA_FILE_NOT_FOUND);
        }

        return mediaFileRepository.findByMediaFileIdAndStatus(mediaFileId, MediaStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(MediaErrorCode.MEDIA_FILE_NOT_FOUND));
    }

    private String validateAndDetectImage(MultipartFile file) {
        if (file == null) {
            throw new BusinessException(MediaErrorCode.MEDIA_FILE_REQUIRED);
        }

        if (file.isEmpty() || file.getSize() <= 0) {
            throw new BusinessException(MediaErrorCode.MEDIA_FILE_EMPTY);
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException(MediaErrorCode.MEDIA_FILE_TOO_LARGE);
        }

        try (InputStream inputStream = file.getInputStream()) {

            byte[] header = inputStream.readNBytes(12);
            String detectedMimeType = detectImageMimeType(header);

            if (detectedMimeType == null) {
                throw new BusinessException(MediaErrorCode.MEDIA_FILE_TYPE_NOT_SUPPORTED);
            }

            return detectedMimeType;

        } catch (IOException exception) {
            throw new BusinessException(MediaErrorCode.MEDIA_FILE_UPLOAD_FAILED);
        }
    }

    private String detectImageMimeType(byte[] data) {
        if (data == null || data.length < 2) {
            return null;
        }


        boolean jpeg = data[0] == (byte) 0xFF && data[1] == (byte) 0xD8;

        if (jpeg) {
            return "image/jpeg";
        }

        boolean png = data.length >= 8
                        && data[0] == (byte) 0x89
                        && data[1] == (byte) 0x50
                        && data[2] == (byte) 0x4E
                        && data[3] == (byte) 0x47
                        && data[4] == (byte) 0x0D
                        && data[5] == (byte) 0x0A
                        && data[6] == (byte) 0x1A
                        && data[7] == (byte) 0x0A;

        if (png) {
            return "image/png";
        }

        boolean webp = data.length >= 12
                        && data[0] == (byte) 0x52
                        && data[1] == (byte) 0x49
                        && data[2] == (byte) 0x46
                        && data[3] == (byte) 0x46
                        && data[8] == (byte) 0x57
                        && data[9] == (byte) 0x45
                        && data[10] == (byte) 0x42
                        && data[11] == (byte) 0x50;

        if (webp) {
            return "image/webp";
        }

        boolean gif = data.length >= 6
                        && data[0] == 'G'
                        && data[1] == 'I'
                        && data[2] == 'F'
                        && data[3] == '8'
                        && (data[4] == '7' || data[4] == '9')
                        && data[5] == 'a';

        if (gif) {
            return "image/gif";
        }

        boolean bmp = data.length >= 2
                        && data[0] == 'B'
                        && data[1] == 'M';

        if (bmp) {
            return "image/bmp";
        }

        boolean tiff = data.length >= 4 && (data[0] == 'I'
                                && data[1] == 'I'
                                && data[2] == (byte) 0x2A
                                && data[3] == (byte) 0x00)
                        || data.length >= 4
                        && (data[0] == 'M'
                                && data[1] == 'M'
                                && data[2] == (byte) 0x00
                                && data[3] == (byte) 0x2A
                );

        if (tiff) {
            return "image/tiff";
        }


        boolean pdf = data.length >= 5
                        && data[0] == '%'
                        && data[1] == 'P'
                        && data[2] == 'D'
                        && data[3] == 'F'
                        && data[4] == '-';

        if (pdf) {
            return "application/pdf";
        }

        boolean compoundBinary = data.length >= 8
                        && data[0] == (byte) 0xD0
                        && data[1] == (byte) 0xCF
                        && data[2] == (byte) 0x11
                        && data[3] == (byte) 0xE0
                        && data[4] == (byte) 0xA1
                        && data[5] == (byte) 0xB1
                        && data[6] == (byte) 0x1A
                        && data[7] == (byte) 0xE1;

        if (compoundBinary) {
            byte[] wordDocumentMarker = "WordDocument".getBytes(StandardCharsets.UTF_16LE);

            for (int index = 0;
                 index <= data.length - wordDocumentMarker.length;
                 index++) {

                boolean matched = true;

                for (int markerIndex = 0;
                     markerIndex < wordDocumentMarker.length;
                     markerIndex++) {

                    if (data[index + markerIndex] != wordDocumentMarker[markerIndex]) {
                        matched = false;
                        break;
                    }
                }

                if (matched) {
                    return "application/msword";
                }
            }
        }

        boolean zip = data.length >= 4
                        && data[0] == 'P'
                        && data[1] == 'K'
                        && (data[2] == (byte) 0x03
                                && data[3] == (byte) 0x04
                                || data[2] == (byte) 0x05
                                && data[3] == (byte) 0x06
                                || data[2] == (byte) 0x07
                                && data[3] == (byte) 0x08
                );

        if (zip) {
            boolean contentTypesFound = false;
            boolean wordFound = false;
            boolean excelFound = false;
            boolean powerPointFound = false;

            int entryCount = 0;
            int maximumEntries = 2_000;

            try (ZipInputStream zipInputStream =
                         new ZipInputStream(
                                 new ByteArrayInputStream(data)
                         )) {

                ZipEntry entry;

                while ((entry = zipInputStream.getNextEntry()) != null) {
                    entryCount++;

                    if (entryCount > maximumEntries) {
                        return null;
                    }

                    String entryName = entry.getName();

                    if ("[Content_Types].xml".equals(entryName)) {
                        contentTypesFound = true;
                    }

                    if ("word/document.xml".equals(entryName)) {
                        wordFound = true;
                    }

                    if ("xl/workbook.xml".equals(entryName)) {
                        excelFound = true;
                    }

                    if ("ppt/presentation.xml".equals(entryName)) {
                        powerPointFound = true;
                    }
                }

            } catch (IOException exception) {
                return null;
            }

            if (contentTypesFound && wordFound) {
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            }

            if (contentTypesFound && excelFound) {
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            }

            if (contentTypesFound && powerPointFound) {
                return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            }
        }

        return null;
    }

    private String extensionFromMimeType(String mimeType) {
        if (mimeType == null || mimeType.isBlank()) {
            throw new BusinessException(
                    MediaErrorCode.MEDIA_FILE_TYPE_NOT_SUPPORTED
            );
        }

        return switch (mimeType.toLowerCase()) {
            case "image/jpeg",
                 "image/jpg",
                 "image/pjpeg" -> "jpg";

            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "image/gif" -> "gif";
            case "image/bmp" -> "bmp";
            case "image/tiff" -> "tiff";

            case "application/pdf", "application/x-pdf" -> "pdf";

            case "application/msword" -> "doc";

            case "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> "docx";

            case "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" -> "xlsx";

            case "application/vnd.openxmlformats-officedocument.presentationml.presentation" -> "pptx";

            default -> throw new BusinessException(MediaErrorCode.MEDIA_FILE_TYPE_NOT_SUPPORTED);
        };
    }

    private String normalizeOriginalFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "unnamed";
        }

        try {
            String normalizedPath = originalFilename.replace('\\', '/');

            String filename = Paths.get(normalizedPath)
                            .getFileName()
                            .toString()
                            .strip()
                            .replaceAll("[\\p{Cntrl}]", "_");

            if (filename.isBlank()) {
                return "unnamed";
            }

            return filename.length() <= 255
                    ? filename
                    : filename.substring(0, 255);

        } catch (InvalidPathException exception) {
            throw new BusinessException(MediaErrorCode.MEDIA_FILE_NAME_INVALID);
        }
    }

    private String calculateSha256(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }

            return HexFormat.of().formatHex(digest.digest());

        } catch (IOException | NoSuchAlgorithmException exception) {
            throw new BusinessException(MediaErrorCode.MEDIA_FILE_CHECKSUM_FAILED);
        }
    }

    private void registerRollbackCleanup(String bucketName, String objectKey) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                            @Override
                            public void afterCompletion(int status) {
                                if (status != TransactionSynchronization.STATUS_COMMITTED) {
                                    safeDeleteObject(bucketName, objectKey);
                                }
                            }
                        }
                );
    }

    private void safeDeleteObject(String bucketName, String objectKey) {
        try {
            r2S3Client.deleteObject(DeleteObjectRequest.builder()
                            .bucket(bucketName)
                            .key(objectKey)
                            .build());

        } catch (Exception exception) {
            log.error("Could not clean up R2 object. bucket={}, key={}", bucketName, objectKey, exception);
        }
    }
}
