package com.elca.elcaconnect.media.service;

import com.elca.elcaconnect.media.entity.MediaFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface MediaFileService {

    MediaFile uploadElderAvatar(UUID elderProfileId, MultipartFile file);

    MediaFile uploadAiChatAttachment(UUID conversationId, MultipartFile file);

    String createReadUrl(UUID mediaFileId);

    void delete(UUID mediaFileId);
}
