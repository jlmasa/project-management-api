package com.jlmasa.pms_backend.identity.dto;

import java.util.UUID;

public record MeResponse(UUID membershipId, UUID organizationId, String organizationName, String displayName, String email) {
}
