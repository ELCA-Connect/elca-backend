package com.elca.elcaconnect.aichat.entity;

import com.elca.elcaconnect.media.entity.MediaFile;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "ai_message_attachment",
        schema = "elca",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_ai_message_attachment_media", columnNames = "media_file_id"),
                @UniqueConstraint(
                        name = "uk_ai_message_attachment_order",
                        columnNames = {"message_id", "display_order"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_ai_message_attachment_message",
                        columnList = "message_id"
                )
        }
)
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AiMessageAttachment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "attachment_id")
    UUID attachmentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "message_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ai_message_attachment_message"))
    AiMessage message;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "media_file_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ai_message_attachment_media"))
    MediaFile mediaFile;

    @Column(name = "display_order", nullable = false)
    Integer displayOrder;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;
}
