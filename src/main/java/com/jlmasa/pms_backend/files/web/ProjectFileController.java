package com.jlmasa.pms_backend.files.web;

import com.jlmasa.pms_backend.files.domain.FileVersion;
import com.jlmasa.pms_backend.files.repository.ProjectFileRepository;
import com.jlmasa.pms_backend.files.service.FileService;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.security.authz.ProjectAccessService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/files")
public class ProjectFileController {

    private final FileService fileService;
    private final ProjectFileRepository projectFileRepository;
    private final ProjectAccessService projectAccessService;
    private final Clock clock;

    public ProjectFileController(FileService fileService, ProjectFileRepository projectFileRepository, ProjectAccessService projectAccessService, Clock clock){
        this.fileService = fileService;
        this.projectFileRepository = projectFileRepository;
        this.projectAccessService = projectAccessService;
        this.clock = clock;
    }

    @PostMapping(consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    public void upload(PmsPrincipal principal, @PathVariable UUID projectId, @RequestParam("file")MultipartFile file,
                       @RequestParam(required = false) String title, @RequestParam(required = false) String folderPath)
        throws Exception {
        if (projectAccessService.activeRole(projectId, principal.membershipId()).isEmpty()){
            throw new AccessDeniedException("Must be a project member to upload files.");
        }
        FileVersion version = fileService.upload(principal, file,title  );
        projectFileRepository.save(new com.jlmasa.pms_backend.files.domain.ProjectFile(projectId, version.getFile(), folderPath,
                principal.membershipId(), clock.instant()));
    }

    @GetMapping
    public List<String> list(PmsPrincipal principal, @PathVariable UUID projectId){
        if (!projectAccessService.canView(projectId, principal.membershipId())){
            throw new AccessDeniedException("Project not visible");
        }
        return projectFileRepository.findByProjectId(projectId).stream()
                .map(pf -> pf.getFile().getTitle()).toList();
    }
}
