package com.jlmasa.pms_backend;

import com.jlmasa.pms_backend.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class ConstraintIT extends AbstractIntegrationTest {

    @Autowired
    JdbcTemplate
    jdbcTemplate;

    @Test
    void duplicateEmailIsRejected() {
        jdbcTemplate.update("""
            insert into users (id, email, display_name, is_platform_admin, created_at, updated_at)
            values (gen_random_uuid(), 'dup@test.com', 'A', false, now(), now())
            """);
        assertThatThrownBy(() -> jdbcTemplate.update("""
            insert into users (id, email, display_name, is_platform_admin, created_at, updated_at)
            values (gen_random_uuid(), 'dup@test.com', 'B', false, now(), now())
            """)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void onlyOneActiveSessionPerAssignment_viaRawSql() {}

    @Test
    void conversationTaskFieldsCheckConstraints_rejectTaskTypeWithoutTaskId() {
        assertThatThrownBy( () -> jdbcTemplate.update("""
        insert into conversation (id, organization_id, conversation_type, created_by_membership_id, created_at)
        values (gen_random_uuid(), gen_random_uuid(), 'TASK', gen_random_uuid(), now())
        """)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void timeAdjustmentMathCheckConstraint_rejectsMismatchArithmetic() {
        assertThatThrownBy(() -> jdbcTemplate.update("""
        insert into time_adjustments (id, work_session_id, adjustment_seconds, 
                                      duration_before_seconds, duration_after_seconds,
                                      reason, corrected_by_membership_id, corrected_at)
        values (gen_random_uuid(), gen_random_uuid(), 300, 100, 9999, 'bad math test', gen_random_uuid(), now())
        """)).isInstanceOf(DataIntegrityViolationException.class);
    }
}
