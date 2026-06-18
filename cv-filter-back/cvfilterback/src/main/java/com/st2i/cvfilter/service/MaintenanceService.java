package com.st2i.cvfilter.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.st2i.cvfilter.dto.DiagnosticsResponse;
import com.st2i.cvfilter.dto.IntegrityIssueResponse;
import com.st2i.cvfilter.exception.ResourceNotFoundException;
import com.st2i.cvfilter.model.Candidate;
import com.st2i.cvfilter.repository.CandidateRepository;

@Service
public class MaintenanceService {

    private static final Logger logger = LoggerFactory.getLogger(MaintenanceService.class);

    private final CandidateRepository candidateRepository;
    private final AlfrescoService alfrescoService;
    private final OllamaEmbeddingService ollamaEmbeddingService;
    private final CandidateParserService candidateParserService;
    private final AuditLogService auditLogService;

    public MaintenanceService(
            CandidateRepository candidateRepository,
            AlfrescoService alfrescoService,
            OllamaEmbeddingService ollamaEmbeddingService,
            CandidateParserService candidateParserService,
            AuditLogService auditLogService
    ) {
        this.candidateRepository = candidateRepository;
        this.alfrescoService = alfrescoService;
        this.ollamaEmbeddingService = ollamaEmbeddingService;
        this.candidateParserService = candidateParserService;
        this.auditLogService = auditLogService;
    }

    public DiagnosticsResponse getDiagnostics() {
        List<Candidate> all = candidateRepository.findAll();
        DiagnosticsResponse resp = new DiagnosticsResponse();
        resp.setTotalCandidates(all.size());
        resp.setCheckedAt(LocalDateTime.now());

        long active = 0, missing = 0, legacyMissing = 0, unverified = 0, noEmbedding = 0, needsReview = 0;
        for (Candidate c : all) {
            String state = resolveDocumentState(c);
            switch (state) {
                case "ACTIVE"          -> active++;
                case "MISSING"         -> missing++;
                case "LEGACY_MISSING"  -> legacyMissing++;
                default                -> unverified++;
            }
            if (c.getEmbedding() == null || c.getEmbedding().isEmpty()) noEmbedding++;
            if ("NEEDS_REVIEW".equals(c.getStatus())) needsReview++;
        }
        resp.setWithActiveDocument(active);
        resp.setWithMissingDocument(missing);
        resp.setWithLegacyMissingDocument(legacyMissing);
        resp.setWithUnverifiedDocument(unverified);
        resp.setWithoutEmbeddings(noEmbedding);
        resp.setNeedingReview(needsReview);
        return resp;
    }

    public List<IntegrityIssueResponse> getIntegrityReport() {
        List<IntegrityIssueResponse> report = new ArrayList<>();
        for (Candidate c : candidateRepository.findAll()) {
            List<String> issues = new ArrayList<>();
            String state = resolveDocumentState(c);

            if ("MISSING".equals(state)) issues.add("No CV document stored");
            if ("LEGACY_MISSING".equals(state)) issues.add("CV reference points to defunct Alfresco node");
            if ("UNVERIFIED".equals(state)) issues.add("Document state not yet verified against Alfresco");
            if (c.getEmbedding() == null || c.getEmbedding().isEmpty()) issues.add("Missing semantic embedding");
            if (isBlank(c.getFullName()) || "unknown".equalsIgnoreCase(c.getFullName())) issues.add("Name unknown or missing");
            if (isBlank(c.getEmail())) issues.add("Email missing");
            if (c.getSkills() == null || c.getSkills().isEmpty()) issues.add("Skills missing");
            if (isBlank(c.getExtractedText())) issues.add("Extracted text missing (reprocessing unavailable)");

            if (!issues.isEmpty()) {
                report.add(new IntegrityIssueResponse(c.getId(), c.getFullName(), state, issues));
            }
        }
        return report;
    }

    public int verifyAlfrescoReferences() {
        List<Candidate> all = candidateRepository.findAll();
        int updated = 0;
        for (Candidate c : all) {
            String nodeId = c.getAlfrescoNodeId();
            String newState;
            if (nodeId == null || nodeId.isBlank()) {
                newState = "MISSING";
            } else {
                boolean exists = alfrescoService.verifyNode(nodeId);
                newState = exists ? "ACTIVE" : "LEGACY_MISSING";
            }
            if (!newState.equals(c.getDocumentState())) {
                logger.info("Candidate {} [{}]: documentState {} → {}",
                        c.getId(), c.getFullName(), c.getDocumentState(), newState);
                c.setDocumentState(newState);
                candidateRepository.save(c);
                updated++;
            }
        }
        auditLogService.log("ALFRESCO_REFERENCES_VERIFIED", "SYSTEM", null,
                "All candidates", "Verified " + all.size() + " candidates, updated " + updated);
        return updated;
    }

    public Candidate reprocessCandidate(String id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));

        if (isBlank(candidate.getExtractedText())) {
            throw new IllegalStateException("Cannot reprocess: no extracted text stored for candidate " + id);
        }

        Candidate reparsed = candidateParserService.parse(
                candidate.getCvFileName(),
                candidate.getContentType(),
                candidate.getExtractedText()
        );

        candidate.setFullName(reparsed.getFullName());
        candidate.setEmail(reparsed.getEmail());
        candidate.setPhone(reparsed.getPhone());
        candidate.setAddress(reparsed.getAddress());
        candidate.setSkills(reparsed.getSkills());
        candidate.setLanguages(reparsed.getLanguages());
        candidate.setYearsOfExperience(reparsed.getYearsOfExperience());
        candidate.setSeniorityLevel(reparsed.getSeniorityLevel());
        candidate.setCurrentJobTitle(reparsed.getCurrentJobTitle());
        candidate.setHighestDegree(reparsed.getHighestDegree());
        candidate.setLinkedinUrl(reparsed.getLinkedinUrl());
        candidate.setGithubUrl(reparsed.getGithubUrl());
        candidate.setPortfolioUrl(reparsed.getPortfolioUrl());
        candidate.setEducationEntries(reparsed.getEducationEntries());
        candidate.setExperienceEntries(reparsed.getExperienceEntries());
        candidate.setProjectEntries(reparsed.getProjectEntries());
        candidate.setCertifications(reparsed.getCertifications());

        List<Double> embedding = ollamaEmbeddingService.createEmbedding(buildSearchableText(candidate));
        if (!embedding.isEmpty()) {
            candidate.setEmbedding(embedding);
        }

        Candidate saved = candidateRepository.save(candidate);
        auditLogService.log("CANDIDATE_REPROCESSED", "CANDIDATE", saved.getId(),
                saved.getFullName(), "Candidate re-parsed from stored extracted text");
        return saved;
    }

    private String resolveDocumentState(Candidate candidate) {
        if (candidate.getDocumentState() != null) return candidate.getDocumentState();
        if (isBlank(candidate.getAlfrescoNodeId())) return "MISSING";
        return "UNVERIFIED";
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String buildSearchableText(Candidate c) {
        StringBuilder sb = new StringBuilder();
        appendIfPresent(sb, c.getFullName());
        appendIfPresent(sb, c.getCurrentJobTitle());
        appendIfPresent(sb, c.getSeniorityLevel());
        appendIfPresent(sb, c.getHighestDegree());
        if (c.getSkills() != null && !c.getSkills().isEmpty()) {
            sb.append("Skills: ").append(String.join(", ", c.getSkills())).append("\n");
        }
        if (c.getLanguages() != null && !c.getLanguages().isEmpty()) {
            sb.append("Languages: ").append(String.join(", ", c.getLanguages())).append("\n");
        }
        if (c.getExperienceEntries() != null && !c.getExperienceEntries().isEmpty()) {
            sb.append("Experience: ").append(String.join("; ", c.getExperienceEntries())).append("\n");
        }
        return sb.toString().replaceAll("\\s+", " ").trim();
    }

    private void appendIfPresent(StringBuilder sb, String value) {
        if (value != null && !value.isBlank()) sb.append(value).append("\n");
    }
}
