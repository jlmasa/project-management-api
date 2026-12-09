package com.jlmasa.pms_backend;

import com.jlmasa.pms_backend.support.AbstractIntegrationTest;
import com.jlmasa.pms_backend.support.FixtureBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@Transactional
class MappingIT extends AbstractIntegrationTest  {

    @Autowired
    FixtureBuilder fixtures;
    @Autowired
    com.jlmasa.pms_backend.task.repository.TaskRepository taskRepository;

    @Test
    void identityProjectTaskRoundTrip() {
        var org = fixtures.organization("Round Trip Co");
        var dept = fixtures.department(org, "Engineering", "ENG");
        var owner = fixtures.member(org, dept, "owner@roundtrip.test");
        var project = fixtures.project(org, owner, "Round Trip Project");
        var task = fixtures.task(project, owner, "Round trip task");
        var reloaded = taskRepository.findById(task.getId()).orElseThrow();
        assertThat(reloaded.getTitle()).isEqualTo("Round trip task");
        assertThat(reloaded.getProjectId()).isEqualTo(project.getId());
    }
}
