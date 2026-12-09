package com.jlmasa.pms_backend.security.authz;

import com.jlmasa.pms_backend.identity.repository.MembershipRoleRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class PermissionServiceTest {

    private final MembershipRoleRepository repo = Mockito.mock(MembershipRoleRepository.class);
    private final PermissionService service = new PermissionService(repo);

    @Test
    void hasPermission_trueWhenCodeIsInTheMembershipsList() {
        UUID membershipId = UUID.randomUUID();

        Mockito.when(repo.findPermissionCodesForMembership(membershipId)).thenReturn(List.of("TASK_CREATE", "ORG_MANAGE"));
        assertThat(service.hasPermission(membershipId, "ORG_MANAGE")).isTrue();
    }

    @Test
    void requirePermission_throwsWithTheMissingCodeWhenAbsent() {
        UUID membershipId = UUID.randomUUID();
        Mockito.when(repo.findPermissionCodesForMembership(membershipId)).thenReturn(List.of());
        assertThatThrownBy(() -> service.requirePermission(membershipId, "AUDIT_VIEW"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("AUDIT_VIEW");
    }
}
