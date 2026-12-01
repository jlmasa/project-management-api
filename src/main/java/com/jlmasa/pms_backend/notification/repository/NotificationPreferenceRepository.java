package com.jlmasa.pms_backend.notification.repository;

import com.jlmasa.pms_backend.notification.domain.DeliveryChannel;
import com.jlmasa.pms_backend.notification.domain.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, UUID> {

    Optional<NotificationPreference> findByOrganizationMembershipIdAndEventTypeAndDeliveryChannel(
            UUID organizationMembershipId, String eventType, DeliveryChannel deliveryChannel);

    List<NotificationPreference> findByOrganizationMembershipId(UUID organizationMembershipId);
}
