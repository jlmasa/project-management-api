package com.jlmasa.pms_backend;

import com.jlmasa.pms_backend.project.repository.ProjectRepository;
import com.jlmasa.pms_backend.support.AbstractIntegrationTest;
import com.jlmasa.pms_backend.support.FixtureBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class RepositoryIT extends AbstractIntegrationTest  {

    @Autowired
    FixtureBuilder fixtures;
    @Autowired
    ProjectRepository projectRepository;

    @Test
    void findVisibleToMembership_respectsTenantAndMembership() {
        var orgA = fixtures.organization("Org A");
        var orgB = fixtures.organization("Org B");
        var deptA = fixtures.department(orgA, "ENG", "ENG");
        var memberA = fixtures.member(orgA, deptA, "a@a.test");
        var memberAOutsider = fixtures.member(orgA, deptA, "a@a.test");
        fixtures.project(orgA, memberA, "A's Project");
        fixtures.project(orgB, fixtures.member(orgB, null, "b@b.test"), "B's Project");

        var visibleToOwner = projectRepository.findVisibleToMembership(orgA.getId(), memberA.getId(),
                org.springframework.data.domain.PageRequest.of(0, 20));
        var visibleToOutsider = projectRepository.findVisibleToMembership(orgA.getId(), memberAOutsider.getId(),
                org.springframework.data.domain.PageRequest.of(0,20));

        assertThat(visibleToOwner.getContent()).hasSize(1);
        assertThat(visibleToOutsider.getContent()).isEmpty();
    }

}
