package com.jlmasa.pms_backend.integration.repository;

import com.jlmasa.pms_backend.integration.domain.Integration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface IntegrationRepository extends JpaRepository<Integration, UUID> {
    List<Integration> findByOrganizationId(UUID organizationId);
}
