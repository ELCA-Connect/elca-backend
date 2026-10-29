package com.elca.elcaconnect.aichat.entity;

import com.elca.elcaconnect.aichat.enums.AiConversationStatus;
import com.elca.elcaconnect.identity.entity.AppUser;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "ai_conversation",
        schema = "elca",
        indexes = {
                @Index(
                        name = "idx_ai_conversation_user_status",
                        columnList = "app_user_id, status"
                ),
                @Index(
                        name = "idx_ai_conversation_last_message",
                        columnList = "last_message_at"
                )
        }
)
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AiConversation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "conversation_id")
    UUID conversationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "app_user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_ai_conversation_app_user"))
    AppUser appUser;

    @Column(name = "title", nullable = false, length = 200)
    String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    AiConversationStatus status;

    @Column(name = "last_message_at")
    Instant lastMessageAt;

    @Version
    @Column(name = "version", nullable = false)
    Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequenceNumber ASC")
    List<AiMessage> messages = new ArrayList<>();
}
