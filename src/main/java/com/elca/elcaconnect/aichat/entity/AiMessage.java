package com.elca.elcaconnect.aichat.entity;

import com.elca.elcaconnect.aichat.enums.AiMessageRole;
import com.elca.elcaconnect.aichat.enums.AiMessageStatus;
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
        name = "ai_message",
        schema = "elca",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_ai_message_conversation_sequence",
                        columnNames = {
                                "conversation_id",
                                "sequence_number"
                        }
                ),
                @UniqueConstraint(
                        name = "uk_ai_message_client_message",
                        columnNames = {"conversation_id", "client_message_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_ai_message_conversation_created",
                        columnList = "conversation_id, created_at"
                ),
                @Index(
                        name = "idx_ai_message_status",
                        columnList = "status"
                )
        }
)
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AiMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "message_id")
    UUID messageId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ai_message_conversation"))
    AiConversation conversation;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_role", nullable = false, length = 30)
    AiMessageRole messageRole;

    @Column(name = "content", columnDefinition = "TEXT")
    String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    AiMessageStatus status;

    @Column(name = "sequence_number", nullable = false)
    Long sequenceNumber;

    @Column(name = "client_message_id")
    UUID clientMessageId;

    @Column(name = "model_name", length = 100)
    String modelName;

    @Column(name = "prompt_version", length = 50)
    String promptVersion;

    @Column(name = "input_tokens")
    Integer inputTokens;

    @Column(name = "output_tokens")
    Integer outputTokens;

    @Column(name = "error_code", length = 100)
    String errorCode;

    @Version
    @Column(name = "version", nullable = false)
    Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    @OneToMany(mappedBy = "message", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    List<AiMessageAttachment> attachments = new ArrayList<>();
}
