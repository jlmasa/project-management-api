package com.jlmasa.pms_backend.support;

import com.jlmasa.pms_backend.identity.domain.Department;
import com.jlmasa.pms_backend.identity.domain.Organization;
import com.jlmasa.pms_backend.identity.domain.OrganizationMembership;
import com.jlmasa.pms_backend.identity.domain.UserAccount;
import com.jlmasa.pms_backend.identity.repository.DepartmentRepository;
import com.jlmasa.pms_backend.identity.repository.OrganizationMembershipRepository;
import com.jlmasa.pms_backend.identity.repository.OrganizationRepository;
import com.jlmasa.pms_backend.identity.repository.UserAccountRepository;
import com.jlmasa.pms_backend.project.domain.Project;
import com.jlmasa.pms_backend.project.domain.ProjectMember;
import com.jlmasa.pms_backend.project.domain.ProjectRole;
import com.jlmasa.pms_backend.project.repository.ProjectMemberRepository;
import com.jlmasa.pms_backend.project.repository.ProjectRepository;
import com.jlmasa.pms_backend.security.JwtService;
import com.jlmasa.pms_backend.task.domain.Task;
import com.jlmasa.pms_backend.task.repository.TaskRepository;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.UUID;

@Component
public class FixtureBuilder {

    private final OrganizationRepository organizationRepository;
    private final DepartmentRepository departmentRepository;
    private final UserAccountRepository userAccountRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final JwtService jwtService;
    private final Clock clock;

    public FixtureBuilder(OrganizationRepository organizationRepository, DepartmentRepository departmentRepository,
                          UserAccountRepository userAccountRepository, OrganizationMembershipRepository membershipRepository,
                          ProjectMemberRepository projectMemberRepository, TaskRepository taskRepository, ProjectRepository
                    projectRepository, JwtService jwtService, Clock clock){
        this.organizationRepository = organizationRepository;
        this.membershipRepository = membershipRepository;
        this.departmentRepository = departmentRepository;
        this.userAccountRepository = userAccountRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.jwtService = jwtService;
        this.clock = clock;
    }

    public Organization organization(String name) {
        return organizationRepository.save(new Organization(name, name.toLowerCase().replace(" ", "-") +
                "-" + UUID.randomUUID(), clock.instant()));
    }
    public Department department(Organization org, String name, String code) {
        return departmentRepository.save(new Department(org, name, code, clock.instant()));
    }
    public OrganizationMembership member(Organization org, Department dept, String email) {
        UserAccount account = userAccountRepository.save(new UserAccount(email, email, clock.instant()));
        return membershipRepository.save(new OrganizationMembership(org, account, dept,
                 clock.instant()));
    }
    public Project project(Organization org, OrganizationMembership owner, String name) {
        Project project = projectRepository.save(new Project(org.getId(), owner.getId(), name, null,
                 clock.instant()));

        projectMemberRepository.save(new ProjectMember(project, owner.getId(), ProjectRole.OWNER,
                 owner.getId(), clock.instant()));
        return project;
    }
    public Task task(Project project, OrganizationMembership creator, String title) {
        return taskRepository.save(new Task(project.getId(), creator.getId(), title, clock.instant()));
    }
    /** A real, signable bearer token for membership — tests authenticate exactly as a real client would
     * (Step 13.4's rule against "testing with an all-powerful token and missing the denial"). */
    public String tokenFor(OrganizationMembership membership) {
        return jwtService.issueAccessToken(membership.getUser().getId(),
                  membership.getOrganization().getId(), membership.getId());
    }
    }
