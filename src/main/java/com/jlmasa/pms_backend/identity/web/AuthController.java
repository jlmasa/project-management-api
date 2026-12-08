package com.jlmasa.pms_backend.identity.web;


import com.jlmasa.pms_backend.identity.dto.ChangePasswordRequest;
import com.jlmasa.pms_backend.identity.dto.LoginRequest;
import com.jlmasa.pms_backend.identity.dto.LoginResponse;
import com.jlmasa.pms_backend.identity.dto.MeResponse;
import com.jlmasa.pms_backend.identity.service.AuthService;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request.email(), request.password(), request.organizationSlug());
        return ResponseEntity.ok(response);
    }
    @GetMapping("/me")
    public MeResponse me(PmsPrincipal principal){
        return authService.currentMemberSummary(principal);
    }

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(PmsPrincipal principal, @Valid @RequestBody ChangePasswordRequest request){
        authService.changePassword(principal, request.currentPassword(), request.newPassword());
    }
}
