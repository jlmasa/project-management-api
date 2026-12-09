package com.jlmasa.pms_backend;

import com.jlmasa.pms_backend.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class MigrationIT extends AbstractIntegrationTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void tableCountIsFortPlusHistoryTable() {
        Integer tableCount = jdbcTemplate.queryForObject("""
                        select count(*) from information_schema.tables
                        where table_schema = 'public' and table_type = 'BASE_TABLE'
                        """, Integer.class);
        assertThat(tableCount).isEqualTo(41);
    }

    @Test
    void manHoursViewExists() {
        Integer viewCount = jdbcTemplate.queryForObject("""
                    select count(*) from information_schema.views where table_name = 
                    'man_hours_assignment_summary'
                """, Integer.class);
        assertThat(viewCount).isEqualTo(1);
    }
}
