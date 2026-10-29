package com.elca.elcaconnect.aichat.mapper;

import com.elca.elcaconnect.aichat.dto.response.AiConversationResponse;
import com.elca.elcaconnect.aichat.dto.response.AiMessageAttachmentResponse;
import com.elca.elcaconnect.aichat.dto.response.AiMessageResponse;
import com.elca.elcaconnect.aichat.entity.AiConversation;
import com.elca.elcaconnect.aichat.entity.AiMessage;
import com.elca.elcaconnect.aichat.entity.AiMessageAttachment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AiChatMapper {
    AiConversationResponse toConversationResponse(AiConversation conversation);

    @Mapping(target = "attachments", source = "attachments")
    AiMessageResponse toMessageResponse(AiMessage message, List<AiMessageAttachmentResponse> attachments);

    @Mapping(target = "mediaFileId", source = "attachment.mediaFile.mediaFileId")
    @Mapping(target = "originalFileName", source = "attachment.mediaFile.originalFileName")
    @Mapping(target = "mimeType", source = "attachment.mediaFile.mimeType")
    @Mapping(target = "fileExtension", source = "attachment.mediaFile.fileExtension")
    @Mapping(target = "fileSize", source = "attachment.mediaFile.fileSize")
    @Mapping(target = "fileType", source = "attachment.mediaFile.fileType")
    @Mapping(target = "readUrl", source = "readUrl")
    AiMessageAttachmentResponse toAttachmentResponse(AiMessageAttachment attachment, String readUrl);
}
