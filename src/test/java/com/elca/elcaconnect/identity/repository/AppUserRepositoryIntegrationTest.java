package com.elca.elcaconnect.identity.repository;

import com.elca.elcaconnect.identity.entity.AppUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("local")
@Transactional
public class AppUserRepositoryIntegrationTest {
    @Autowired
    private AppUserRepository appUserRepository;

    @Test
    void shouldSaveAndFindAppUserUsingJpa() {
        AppUser user = AppUser.create(
                "integration-test-subject",
                "integration.test@elca.local",
                "Integration",
                "Test"
        );

        AppUser savedUser = appUserRepository.saveAndFlush(user);
        Optional<AppUser> foundUser = appUserRepository.findByKeycloakSubject("integration-test-subject");

        assertThat(savedUser.getId()).isNotNull();
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getEmail())
                .isEqualTo("integration.test@elca.local");
    }
}
