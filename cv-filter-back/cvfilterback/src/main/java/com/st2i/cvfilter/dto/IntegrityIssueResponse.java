package com.st2i.cvfilter.dto;

import java.util.List;

public class IntegrityIssueResponse {

    private String candidateId;
    private String candidateName;
    private String documentState;
    private List<String> issues;

    public IntegrityIssueResponse() {
    }

    public IntegrityIssueResponse(String candidateId, String candidateName, String documentState, List<String> issues) {
        this.candidateId = candidateId;
        this.candidateName = candidateName;
        this.documentState = documentState;
        this.issues = issues;
    }

    public String getCandidateId() { return candidateId; }
    public void setCandidateId(String candidateId) { this.candidateId = candidateId; }

    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

    public String getDocumentState() { return documentState; }
    public void setDocumentState(String documentState) { this.documentState = documentState; }

    public List<String> getIssues() { return issues; }
    public void setIssues(List<String> issues) { this.issues = issues; }
}
