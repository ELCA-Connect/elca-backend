package com.elca.elcaconnect.aichat.repository;

import com.elca.elcaconnect.aichat.entity.AiMessageAttachment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface AiMessageAttachmentRepository extends JpaRepository<AiMessageAttachment, UUID> {
    @EntityGraph(attributePaths = "mediaFile")
    List<AiMessageAttachment> findAllByMessage_MessageIdOrderByDisplayOrderAsc(UUID messageId);

    @EntityGraph(attributePaths = "mediaFile")
    List<AiMessageAttachment> findAllByMessage_MessageIdInOrderByMessage_MessageIdAscDisplayOrderAsc(Collection<UUID> messageIds);

    long countByMessage_MessageId(UUID messageId);

}
