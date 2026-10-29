package com.elca.elcaconnect.aichat.repository;

import com.elca.elcaconnect.aichat.entity.AiMessage;
import com.elca.elcaconnect.aichat.enums.AiMessageRole;
import com.elca.elcaconnect.aichat.enums.AiMessageStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiMessageRepository extends JpaRepository<AiMessage, UUID> {
    Optional<AiMessage> findByConversation_ConversationIdAndClientMessageId(
            UUID conversationId,
            UUID clientMessageId
    );

    Optional<AiMessage> findByConversation_ConversationIdAndSequenceNumberAndMessageRole(
            UUID conversationId,
            Long sequenceNumber,
            AiMessageRole messageRole
    );

    Optional<AiMessage> findTopByConversation_ConversationIdOrderBySequenceNumberDesc(UUID conversationId);

    List<AiMessage> findAllByConversation_ConversationIdOrderBySequenceNumberAsc(UUID conversationId);

    List<AiMessage> findAllByConversation_ConversationIdAndStatusAndSequenceNumberLessThanOrderBySequenceNumberDesc(
            UUID conversationId,
            AiMessageStatus status,
            Long sequenceNumber,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "conversation")
    Optional<AiMessage> findByMessageId(UUID messageId);
}
