package com.jlmasa.pms_backend.identity.web;

import com.jlmasa.pms_backend.identity.domain.Organization;
import com.jlmasa.pms_backend.identity.repository.OrganizationRepository;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Clock;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {

    public record CreateOrganizationRequest(@NotBlank String name, String slug){}
    public record OrganizationResponse(UUID id, String name, String slug){}

    private final OrganizationRepository organizationRepository;
    private final Clock clock;

    public OrganizationController(OrganizationRepository organizationRepository, Clock clock){
        this.organizationRepository = organizationRepository;
        this.clock = clock;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public OrganizationResponse create(PmsPrincipal principal, @jakarta.validation.Valid @RequestBody CreateOrganizationRequest request){
        if (organizationRepository.findBySlug(request.slug()).isPresent()){
            throw new IllegalStateException("That slug is already taken.");
        }
        Organization organization = organizationRepository.save(new
                Organization(request.name(), request.slug(), clock.instant()));
        return new OrganizationResponse(organization.getId(), organization.getName(), organization.getSlug());
    }
}
