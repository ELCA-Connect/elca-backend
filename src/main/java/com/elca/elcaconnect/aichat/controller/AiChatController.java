package com.elca.elcaconnect.aichat.controller;

import com.elca.elcaconnect.aichat.dto.request.AiChatRequest;
import com.elca.elcaconnect.aichat.dto.request.AiConversationRenameRequest;
import com.elca.elcaconnect.aichat.dto.response.AiChatResponse;
import com.elca.elcaconnect.aichat.dto.response.AiConversationDetailResponse;
import com.elca.elcaconnect.aichat.dto.response.AiConversationResponse;
import com.elca.elcaconnect.aichat.service.AiChatService;
import com.elca.elcaconnect.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

import static com.elca.elcaconnect.aichat.error.validation.AiValidationCode.PAGE_INVALID;
import static com.elca.elcaconnect.aichat.error.validation.AiValidationCode.PAGE_SIZE_INVALID;
import static com.elca.elcaconnect.aichat.error.validation.AiValidationCode.CLIENT_MESSAGE_ID_REQUIRED;
import static com.elca.elcaconnect.aichat.error.validation.AiValidationCode.MESSAGE_CONTENT_TOO_LONG;
import static com.elca.elcaconnect.aichat.error.validation.AiValidationCode.VERSION_INVALID;
import static com.elca.elcaconnect.aichat.error.validation.AiValidationCode.VERSION_REQUIRED;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@Validated
@ConditionalOnProperty(prefix = "app.ai.provider", name = "enabled", havingValue = "true")
@Tag(name = "AI Chat", description = "Chat với trợ lý AI và quản lý lịch sử hội thoại")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiChatController {

    AiChatService aiChatService;

    @PostMapping(value = "/chat", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Gửi câu hỏi cho trợ lý AI")
    public ResponseEntity<ApiResponse<AiChatResponse>> chat(
            @RequestParam(required = false) UUID conversationId,
            @RequestParam @NotNull(message = CLIENT_MESSAGE_ID_REQUIRED) UUID clientMessageId,
            @RequestParam(required = false)
            @Size(max = 4_000, message = MESSAGE_CONTENT_TOO_LONG) String message,
            @RequestPart(value = "images", required = false) List<MultipartFile> images
    ) {
        AiChatRequest request = new AiChatRequest(conversationId, clientMessageId, message);
        AiChatResponse response = aiChatService.chat(request, images);
        return ResponseEntity.ok(ApiResponse.success("AI response generated successfully", response));
    }

    @GetMapping("/conversations")
    @PreAuthorize("hasRole('FAMILY_MEMBER')")
    @Operation(summary = "Lấy danh sách cuộc hội thoại của người dùng")
    public ResponseEntity<ApiResponse<Page<AiConversationResponse>>> getMyConversations(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = PAGE_INVALID) int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = PAGE_SIZE_INVALID)
            @Max(value = 50, message = PAGE_SIZE_INVALID) int size
    ) {
        Page<AiConversationResponse> response = aiChatService.getMyConversations(PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/conversations/{conversationId}")
    @PreAuthorize("hasRole('FAMILY_MEMBER')")
    @Operation(summary = "Xem cuộc hội thoại và toàn bộ tin nhắn")
    public ResponseEntity<ApiResponse<AiConversationDetailResponse>> getConversation(
            @PathVariable UUID conversationId
    ) {
        return ResponseEntity.ok(ApiResponse.success(aiChatService.getConversation(conversationId)));
    }

    @PatchMapping("/conversations/{conversationId}")
    @PreAuthorize("hasRole('FAMILY_MEMBER')")
    @Operation(summary = "Đổi tên cuộc hội thoại")
    public ResponseEntity<ApiResponse<AiConversationResponse>> renameConversation(
            @PathVariable UUID conversationId,
            @Valid @RequestBody AiConversationRenameRequest request
    ) {
        AiConversationResponse response = aiChatService.renameConversation(conversationId, request);
        return ResponseEntity.ok(ApiResponse.success("AI conversation renamed successfully", response));
    }

    @DeleteMapping("/conversations/{conversationId}")
    @PreAuthorize("hasRole('FAMILY_MEMBER')")
    @Operation(summary = "Lưu trữ cuộc hội thoại")
    public ResponseEntity<ApiResponse<Void>> archiveConversation(
            @PathVariable UUID conversationId,
            @RequestParam
            @NotNull(message = VERSION_REQUIRED)
            @PositiveOrZero(message = VERSION_INVALID) Long version
    ) {
        aiChatService.archiveConversation(conversationId, version);
        return ResponseEntity.ok(ApiResponse.<Void>success("AI conversation archived successfully", null));
    }
}
