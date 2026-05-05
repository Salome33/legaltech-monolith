package com.legaltech.auditapi.controller;

import com.legaltech.auditapi.auth.AuthService;
import com.legaltech.auditapi.dto.audit.AuditDtos;
import com.legaltech.auditapi.dto.auth.AuthDtos;
import com.legaltech.auditapi.service.AuditServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiControllers {
    private final AuthService authService;
    private final AuditServices auditServices;
    public ApiControllers(AuthService authService, AuditServices auditServices) { this.authService = authService; this.auditServices = auditServices; }

    @PostMapping("/auth/register")
    public ResponseEntity<AuthDtos.AuthResponse> register(@Valid @RequestBody AuthDtos.RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
    }
    @PostMapping("/auth/login")
    public ResponseEntity<AuthDtos.AuthResponse> login(@Valid @RequestBody AuthDtos.LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }
    @GetMapping("/audits/ping")
    public ResponseEntity<Map<String, String>> ping() { return ResponseEntity.ok(Map.of("status", "ok")); }
    @PostMapping("/audits/analyze")
    public ResponseEntity<AuditDtos.ContractAuditResponse> analyze(@Valid @RequestBody AuditDtos.ContractAuditRequest req) {
        return ResponseEntity.ok(auditServices.analyze(req));
    }
    @PostMapping("/audits/score")
    public ResponseEntity<AuditDtos.RiskScoreResponse> score(@Valid @RequestBody AuditDtos.ContractAuditRequest req) {
        return ResponseEntity.ok(auditServices.score(auditServices.analyze(req)));
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> onIllegalArg(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }
}
