package com.elca.elcaconnect.identity.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(name = "app_user", schema = "elca",
        uniqueConstraints = {@UniqueConstraint(
                name = "uk_app_user_keycloak_subject",
                columnNames = "keycloak_subject"
        )
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(
            name = "keycloak_subject",
            nullable = false,
            updatable = false,
            length = 255
    )
    String keycloakSubject;

    @Column(name = "email", length = 320)
    String email;

    @Setter
    @Column(name = "first_name", length = 100)
    String firstName;

    @Setter
    @Column(name = "last_name", length = 100)
    String lastName;

    @Setter
    @Column(name = "phone_number", length = 20)
    String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    AppUserStatus status;

    @Version
    @Column(name = "version", nullable = false)
    Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    public static AppUser create(
            String keycloakSubject,
            String email,
            String firstName,
            String lastName
    ) {
        AppUser user = new AppUser();
        user.keycloakSubject = keycloakSubject;
        user.email = email;
        user.firstName = firstName;
        user.lastName = lastName;
        user.status = AppUserStatus.ACTIVE;
        return user;
    }

    public void synchronizeEmail(String email) {
        this.email = email;
    }

    public void changeStatus(AppUserStatus status) {
        this.status = status;
    }

    public boolean isActive() {
        return status == AppUserStatus.ACTIVE;
    }
}
