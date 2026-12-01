package com.jlmasa.pms_backend.integration.repository;

import com.jlmasa.pms_backend.integration.domain.AutomationRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AutomationRuleRepository extends JpaRepository<AutomationRule, UUID> {
    List<AutomationRule> findByOrganizationIdAndEnabledTrue(UUID organizationId);
}
