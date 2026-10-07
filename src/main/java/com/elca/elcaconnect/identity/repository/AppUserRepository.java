package com.elca.elcaconnect.identity.repository;

import com.elca.elcaconnect.identity.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
    Optional<AppUser> findByKeycloakSubject(String keycloakSubject);
    boolean existsByKeycloakSubject(String keycloakSubject);
    Optional<AppUser> findByEmailIgnoreCase(String email);
}
