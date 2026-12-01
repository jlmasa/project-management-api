package com.jlmasa.pms_backend.identity.service;

import com.jlmasa.pms_backend.audit.repository.AuditLogRepository;
import com.jlmasa.pms_backend.identity.domain.*;
import com.jlmasa.pms_backend.identity.repository.*;
import com.jlmasa.pms_backend.notification.domain.AuditLog;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.UUID;

@Service
public class RoleAssignmentService {

    private final OrganizationRepository organizationRepository;
    private final DepartmentRepository departmentRepository;
    private final RoleRepository roleRepository;
    private final MembershipRoleRepository membershipRoleRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final AuditLogRepository auditLogRepository;
    private final Clock clock;
    public RoleAssignmentService(OrganizationRepository organizationRepository,
                                 DepartmentRepository departmentRepository, RoleRepository roleRepository,
                                 MembershipRoleRepository membershipRoleRepository,
                                 OrganizationMembershipRepository membershipRepository,
                                 AuditLogRepository auditLogRepository, Clock clock) {
        this.organizationRepository = organizationRepository;
        this.departmentRepository = departmentRepository;
        this.roleRepository = roleRepository;
        this.membershipRoleRepository = membershipRoleRepository;
        this.membershipRepository = membershipRepository;
        this.auditLogRepository = auditLogRepository;
        this.clock = clock;
    }

    public Organization organizationOf(PmsPrincipal principal){
        return organizationRepository.findById(principal.organizationId()).orElseThrow();
    }

    public Department departmentOf(UUID departmentId){
        return departmentRepository.findById(departmentId).orElseThrow();
    }

    @Transactional
    public void assign(PmsPrincipal actingPrincipal, UUID targetMembershipId, UUID roleId){
        if (targetMembershipId.equals(actingPrincipal.membershipId())){
            throw new AccessDeniedException("A member cannot assign a role to themself.");
        }
        OrganizationMembership target = membershipRepository
                .findByIdAndOrganizationId(targetMembershipId, actingPrincipal.organizationId())
                .orElseThrow(() -> new AccessDeniedException("Membership not found."));
        Role role = roleRepository.findById(roleId).orElseThrow();
        if (role.getOrganization() != null
        && !role.getOrganization().getId().equals(actingPrincipal.organizationId())){
            throw new AccessDeniedException("Role not found.");
        }
        MembershipRoleId id = new MembershipRoleId(target.getId(), role.getId());
        if(!membershipRoleRepository.existsById(id)){
            if (!membershipRoleRepository.existsById(id)){
                membershipRoleRepository.save(
                        new MembershipRole(target,role,actingPrincipal.membershipId(), clock.instant()));
            }
            AuditLog audit = new AuditLog(actingPrincipal.organizationId(), "ROLE_ASSIGNED","membership_roles",target.getId(), clock.instant());
            audit.withActor(actingPrincipal.membershipId());
            audit.withTarget(target.getId());
            auditLogRepository.save(audit);
        }
    }
}
