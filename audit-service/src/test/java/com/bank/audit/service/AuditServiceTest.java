package com.bank.audit.service;

import com.bank.audit.model.AuditEntry;
import com.bank.audit.model.AuditAction;
import com.bank.audit.repository.AuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Audit Service Tests")
class AuditServiceTest {

    @Mock
    private AuditRepository auditRepository;

    @InjectMocks
    private AuditService auditService;

    private AuditEntry testAuditEntry;

    @BeforeEach
    void setUp() {
        testAuditEntry = AuditEntry.builder()
                .id(UUID.randomUUID())
                .entityType("Account")
                .entityId("ACC-001")
                .action(AuditAction.CREATED)
                .userId("user-123")
                .details("Account created")
                .build();
    }

    @Nested
    @DisplayName("Create Audit Entry")
    class CreateAuditEntry {

        @Test
        @DisplayName("Should create audit entry successfully")
        void shouldCreateAuditEntrySuccessfully() {
            // Given
            when(auditRepository.save(any(AuditEntry.class))).thenReturn(testAuditEntry);

            // When
            AuditEntry result = auditService.createAuditEntry(
                    testAuditEntry.getEntityType(),
                    testAuditEntry.getEntityId(),
                    testAuditEntry.getAction(),
                    testAuditEntry.getUserId(),
                    testAuditEntry.getDetails()
            );

            // Then
            assertThat(result).isNotNull();
            verify(auditRepository, times(1)).save(any(AuditEntry.class));
        }
    }

    @Nested
    @DisplayName("Get Audit Entries")
    class GetAuditEntries {

        @Test
        @DisplayName("Should get audit entries by entity")
        void shouldGetAuditEntriesByEntity() {
            // Given
            when(auditRepository.findByEntityTypeAndEntityId("Account", "ACC-001"))
                    .thenReturn(List.of(testAuditEntry));

            // When
            List<AuditEntry> result = auditService.getAuditEntriesByEntity("Account", "ACC-001");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            verify(auditRepository, times(1)).findByEntityTypeAndEntityId("Account", "ACC-001");
        }

        @Test
        @DisplayName("Should get audit entries by user")
        void shouldGetAuditEntriesByUser() {
            // Given
            when(auditRepository.findByUserId("user-123")).thenReturn(List.of(testAuditEntry));

            // When
            List<AuditEntry> result = auditService.getAuditEntriesByUser("user-123");

            // Then
            assertThat(result).isNotEmpty();
            verify(auditRepository, times(1)).findByUserId("user-123");
        }

        @Test
        @DisplayName("Should get audit entries by action")
        void shouldGetAuditEntriesByAction() {
            // Given
            when(auditRepository.findByAction(AuditAction.CREATED)).thenReturn(List.of(testAuditEntry));

            // When
            List<AuditEntry> result = auditService.getAuditEntriesByAction(AuditAction.CREATED);

            // Then
            assertThat(result).isNotEmpty();
            verify(auditRepository, times(1)).findByAction(AuditAction.CREATED);
        }

        @Test
        @DisplayName("Should return empty list when no entries found")
        void shouldReturnEmptyListWhenNoEntriesFound() {
            // Given
            when(auditRepository.findByEntityTypeAndEntityId("Account", "ACC-999"))
                    .thenReturn(List.of());

            // When
            List<AuditEntry> result = auditService.getAuditEntriesByEntity("Account", "ACC-999");

            // Then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Search Audit Entries")
    class SearchAuditEntries {

        @Test
        @DisplayName("Should search audit entries")
        void shouldSearchAuditEntries() {
            // Given
            when(auditRepository.findByDetailsContainingIgnoreCase("created"))
                    .thenReturn(List.of(testAuditEntry));

            // When
            List<AuditEntry> result = auditService.searchAuditEntries("created");

            // Then
            assertThat(result).isNotEmpty();
            verify(auditRepository, times(1)).findByDetailsContainingIgnoreCase("created");
        }
    }
}
