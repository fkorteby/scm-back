package com.simple_cabinet_medical.Backend.controller;

import com.simple_cabinet_medical.Backend.dto.UtilisateurDto;
import com.simple_cabinet_medical.Backend.payload.request.LoginRequest;
import com.simple_cabinet_medical.Backend.payload.request.RegisterUserRequest;
import com.simple_cabinet_medical.Backend.payload.response.LoginResponse;
import com.simple_cabinet_medical.Backend.dto.audit.AuditEvent;
import com.simple_cabinet_medical.Backend.exception.InvalidCredentialsException;
import com.simple_cabinet_medical.Backend.model.AuditLog;
import com.simple_cabinet_medical.Backend.service.AuthenticationService;
import com.simple_cabinet_medical.Backend.service.audit.AuditService;
import com.simple_cabinet_medical.Backend.utils.RecaptchaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RequestMapping("/api/v1/auth")
@RestController
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final RecaptchaService recaptchaService;
    private final AuditService auditService;

    public AuthenticationController(AuthenticationService authenticationService,
                                    RecaptchaService recaptchaService,
                                    AuditService auditService) {
        this.authenticationService = authenticationService;
        this.recaptchaService = recaptchaService;
        this.auditService = auditService;
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','MEDECIN_PRINCIPAL')")
    @PostMapping("/signup")
    public ResponseEntity<UtilisateurDto> register(@RequestBody RegisterUserRequest request) {
        UtilisateurDto registeredUser = authenticationService.signup(request);
        return ResponseEntity.ok(registeredUser);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        // recaptchaService.validateToken(request.getRecaptchaToken(), "login");
        try {
            LoginResponse response = authenticationService.login(request);
            recordLogin(request, response, httpRequest, HttpStatus.OK.value(), null);
            return ResponseEntity.ok(response);
        } catch (Exception exception) {
            int status = exception instanceof ResponseStatusException responseStatus
                    ? responseStatus.getStatusCode().value()
                    : exception instanceof InvalidCredentialsException
                            ? HttpStatus.UNAUTHORIZED.value()
                            : HttpStatus.INTERNAL_SERVER_ERROR.value();
            recordLogin(request, null, httpRequest, status, exception.getMessage());
            throw exception;
        }
    }

    private void recordLogin(LoginRequest request, LoginResponse response,
                             HttpServletRequest httpRequest, int status, String error) {
        try {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("nomUtilisateur", request.getNomUtilisateur());
            if (error != null) {
                details.put("erreur", error);
            }

            auditService.log(new AuditEvent(
                    response != null ? response.getClient() : null,
                    null,
                    response != null ? response.getId() : null,
                    request.getNomUtilisateur(),
                    "authentification",
                    response != null ? String.valueOf(response.getId()) : request.getNomUtilisateur(),
                    AuditLog.ActionType.CONNEXION,
                    status,
                    resolveClientIp(httpRequest),
                    null,
                    details,
                    false,
                    null
            ));
        } catch (Exception ignored) {
            // L'audit ne doit jamais bloquer ou modifier le résultat du login.
        }
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",", 2)[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        return realIp != null && !realIp.isBlank()
                ? realIp.trim()
                : request.getRemoteAddr();
    }
    @PatchMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@RequestBody Map<String, String> request,@RequestParam String recaptchaToken) {
        recaptchaService.validateToken(recaptchaToken, "reset_password");
        String userName = request.get("userName");
        authenticationService.resertPassword(userName);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/currentUser")
    public ResponseEntity<UtilisateurDto> getCurrentUser() {
        UtilisateurDto utilisateurDto = authenticationService.getCurrentUser();
        return new ResponseEntity<>(utilisateurDto, HttpStatus.OK);
    }

    //    @PreAuthorize("@authz.hasChangePasswordCustomPermission(#id)")
    @PatchMapping("change-password")
    public ResponseEntity<Void> changePassword(@RequestBody Map<String, String> request) {
        String newPassword = request.get("newPassword");
        String oldPassword = request.get("currentPassword");
        authenticationService.changePassword(oldPassword, newPassword);
        return ResponseEntity.ok().build();
    }
}

