package com.gautam.bank.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.gautam.bank.model.AppUser;
import com.gautam.bank.model.UserRole;
import com.gautam.bank.repository.AppUserRepository;

@ExtendWith(MockitoExtension.class)
class FirstAdminCreatorTest {

    private static final String PASSWORD = "test-password";

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuditService auditService;

    @Test
    void shouldCreateAdminWithHashedPassword() {

        when(appUserRepository.findByRoleOrderById(UserRole.ADMIN)).thenReturn(List.of());
        when(passwordEncoder.encode(PASSWORD)).thenReturn("hashed");

        startApplicationWith(PASSWORD);

        ArgumentCaptor<AppUser> savedUser = ArgumentCaptor.forClass(AppUser.class);
        verify(appUserRepository).save(savedUser.capture());

        assertEquals("admin", savedUser.getValue().getUsername());
        assertEquals("hashed", savedUser.getValue().getPassword());
        assertEquals(UserRole.ADMIN, savedUser.getValue().getRole());
    }

    @Test
    void shouldDoNothingWhenAdminAlreadyExists() {

        when(appUserRepository.findByRoleOrderById(UserRole.ADMIN)).thenReturn(List.of(new AppUser()));

        startApplicationWith(PASSWORD);

        verify(appUserRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "short"})
    void shouldNotCreateAdminWithoutProperPassword(String password) {

        when(appUserRepository.findByRoleOrderById(UserRole.ADMIN)).thenReturn(List.of());

        startApplicationWith(password);

        verify(appUserRepository, never()).save(any());
    }

    @Test
    void shouldNotTurnExistingUserIntoAdmin() {

        when(appUserRepository.findByRoleOrderById(UserRole.ADMIN)).thenReturn(List.of());
        when(appUserRepository.existsByUsername("admin")).thenReturn(true);

        startApplicationWith(PASSWORD);

        verify(appUserRepository, never()).save(any());
    }

    private void startApplicationWith(String password) {
        new FirstAdminCreator(
                appUserRepository,
                passwordEncoder,
                auditService,
                "admin",
                "admin@example.com",
                password
        ).run(null);
    }
}
