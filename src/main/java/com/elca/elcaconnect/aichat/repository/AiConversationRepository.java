package com.elca.elcaconnect.aichat.repository;

import com.elca.elcaconnect.aichat.entity.AiConversation;
import com.elca.elcaconnect.aichat.enums.AiConversationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiConversationRepository extends JpaRepository<AiConversation, UUID> {
    Optional<AiConversation> findByConversationIdAndAppUser_Id(UUID conversationId, UUID appUserId);

    Page<AiConversation> findAllByAppUser_IdAndStatusOrderByLastMessageAtDescCreatedAtDesc(
            UUID appUserId,
            AiConversationStatus status,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AiConversation> findLockedByConversationIdAndAppUser_Id(UUID conversationId, UUID appUserId);
}
