package com.elca.elcaconnect.aichat.service;

import com.elca.elcaconnect.aichat.dto.request.AiChatRequest;
import com.elca.elcaconnect.aichat.dto.request.AiConversationRenameRequest;
import com.elca.elcaconnect.aichat.dto.response.AiChatResponse;
import com.elca.elcaconnect.aichat.dto.response.AiConversationDetailResponse;
import com.elca.elcaconnect.aichat.dto.response.AiConversationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface AiChatService {
    AiChatResponse chat(AiChatRequest request, List<MultipartFile> images);

    Page<AiConversationResponse> getMyConversations(Pageable pageable);

    AiConversationDetailResponse getConversation(UUID conversationId);

    AiConversationResponse renameConversation(UUID conversationId, AiConversationRenameRequest request);

    void archiveConversation(UUID conversationId, Long version);
}
