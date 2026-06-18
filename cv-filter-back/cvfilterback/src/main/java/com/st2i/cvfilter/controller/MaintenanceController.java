package com.st2i.cvfilter.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.st2i.cvfilter.dto.DiagnosticsResponse;
import com.st2i.cvfilter.dto.IntegrityIssueResponse;
import com.st2i.cvfilter.model.Candidate;
import com.st2i.cvfilter.service.MaintenanceService;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping("/diagnostics")
    public DiagnosticsResponse getDiagnostics() {
        return maintenanceService.getDiagnostics();
    }

    @GetMapping("/integrity-report")
    public List<IntegrityIssueResponse> getIntegrityReport() {
        return maintenanceService.getIntegrityReport();
    }

    @PostMapping("/maintenance/verify-alfresco")
    public Map<String, Object> verifyAlfrescoReferences() {
        int updated = maintenanceService.verifyAlfrescoReferences();
        return Map.of(
                "updated", updated,
                "message", "Alfresco reference verification complete. " + updated + " candidate(s) updated."
        );
    }

    @PostMapping("/maintenance/reprocess/{id}")
    public Candidate reprocessCandidate(@PathVariable String id) {
        return maintenanceService.reprocessCandidate(id);
    }
}
