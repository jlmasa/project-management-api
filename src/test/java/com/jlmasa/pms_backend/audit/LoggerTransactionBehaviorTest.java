package com.jlmasa.pms_backend.audit;

import com.jlmasa.pms_backend.TestcontainersConfiguration;
import com.jlmasa.pms_backend.audit.repository.ActivityLogRepository;
import com.jlmasa.pms_backend.audit.repository.AuditLogRepository;
import com.jlmasa.pms_backend.audit.service.ActivityLogger;
import com.jlmasa.pms_backend.audit.service.AuditLogger;
import com.jlmasa.pms_backend.identity.domain.Organization;
import com.jlmasa.pms_backend.identity.repository.OrganizationRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Deliberately NOT @Transactional: each test drives its own caller transaction so it can roll it back
 * and then observe what survived. Both log tables have an FK to organizations, so a real,
 * committed organization is created per test and removed afterwards.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@ActiveProfiles("test")
class LoggerTransactionBehaviorTest {

    @Autowired ActivityLogger activityLogger;
    @Autowired AuditLogger auditLogger;
    @Autowired ActivityLogRepository activityLogRepository;
    @Autowired AuditLogRepository auditLogRepository;
    @Autowired OrganizationRepository organizationRepository;
    @Autowired PlatformTransactionManager txManager;
    @Autowired JdbcTemplate jdbc;

    private UUID orgId;

    @BeforeEach
    void createOrganization() {
        String slug = "logger-test-" + UUID.randomUUID();
        orgId = new TransactionTemplate(txManager).execute(status ->
                organizationRepository.save(new Organization("Logger Test", slug, Instant.now())).getId());
    }

    @AfterEach
    void cleanUp() {
        // Runs outside any transaction (autocommit). Children first because of the FKs.
        jdbc.update("delete from audit_logs where organization_id = ?", orgId);
        jdbc.update("delete from activity_logs where organization_id = ?", orgId);
        jdbc.update("delete from organizations where id = ?", orgId);
    }

    @Test
    void activityLogJoinsCallerTransaction_andRollsBackWithIt() {
        long before = activityLogRepository.count();

        new TransactionTemplate(txManager).executeWithoutResult(status -> {
            activityLogger.log(orgId, "TEST_EVENT", null, null, null, null,
                    null, null, null, null, null);
            // visible inside the caller's transaction...
            assertThat(activityLogRepository.count()).isEqualTo(before + 1);
            status.setRollbackOnly();
        });

        // ...and gone once the caller rolled back
        assertThat(activityLogRepository.count()).isEqualTo(before);
    }

    @Test
    void auditLogSurvivesEvenInsideARolledBackCallerTransaction() {
        long before = auditLogRepository.count();

        new TransactionTemplate(txManager).executeWithoutResult(status -> {
            auditLogger.log(orgId, "TEST_DENIAL", "test_entity", null, null, null,
                    "127.0.0.1", "JUnit", null);
            status.setRollbackOnly();
        });

        // the audit row committed in its own REQUIRES_NEW transaction, so the rollback didn't touch it
        assertThat(auditLogRepository.count()).isEqualTo(before + 1);
    }
}
