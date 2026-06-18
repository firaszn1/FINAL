package com.st2i.cvfilter.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.st2i.cvfilter.dto.AuditLogPageResponse;
import com.st2i.cvfilter.service.AuditLogService;

@RestController
@RequestMapping("/api/admin/audit-logs")
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public AuditLogPageResponse getAuditLogs(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo
    ) {
        return auditLogService.findPage(page, size, actor, action, targetType, keyword, dateFrom, dateTo);
    }

    @GetMapping("/export")
    public ResponseEntity<String> exportAuditLogs(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo,
            @RequestParam(defaultValue = "csv") String format
    ) {
        String content = auditLogService.exportLogs(actor, action, targetType, keyword, dateFrom, dateTo, format);
        boolean isTxt = "txt".equalsIgnoreCase(format);
        String ext = isTxt ? "txt" : "csv";
        String datePart = "";
        if (dateFrom != null && !dateFrom.isBlank() && dateTo != null && !dateTo.isBlank()) {
            datePart = "_" + dateFrom.trim() + "_" + dateTo.trim();
        } else if (dateFrom != null && !dateFrom.isBlank()) {
            datePart = "_from-" + dateFrom.trim();
        } else if (dateTo != null && !dateTo.isBlank()) {
            datePart = "_to-" + dateTo.trim();
        }
        String filename = "audit-logs" + datePart + "." + ext;
        String mediaType = isTxt ? "text/plain" : "text/csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(mediaType + "; charset=utf-8"))
                .body(content);
    }
}
