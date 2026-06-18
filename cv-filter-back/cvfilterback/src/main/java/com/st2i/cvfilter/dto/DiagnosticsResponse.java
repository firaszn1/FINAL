package com.st2i.cvfilter.dto;

import java.time.LocalDateTime;

public class DiagnosticsResponse {

    private long totalCandidates;
    private long withActiveDocument;
    private long withMissingDocument;
    private long withLegacyMissingDocument;
    private long withUnverifiedDocument;
    private long withoutEmbeddings;
    private long needingReview;
    private LocalDateTime checkedAt;

    public DiagnosticsResponse() {
    }

    public long getTotalCandidates() { return totalCandidates; }
    public void setTotalCandidates(long totalCandidates) { this.totalCandidates = totalCandidates; }

    public long getWithActiveDocument() { return withActiveDocument; }
    public void setWithActiveDocument(long withActiveDocument) { this.withActiveDocument = withActiveDocument; }

    public long getWithMissingDocument() { return withMissingDocument; }
    public void setWithMissingDocument(long withMissingDocument) { this.withMissingDocument = withMissingDocument; }

    public long getWithLegacyMissingDocument() { return withLegacyMissingDocument; }
    public void setWithLegacyMissingDocument(long withLegacyMissingDocument) { this.withLegacyMissingDocument = withLegacyMissingDocument; }

    public long getWithUnverifiedDocument() { return withUnverifiedDocument; }
    public void setWithUnverifiedDocument(long withUnverifiedDocument) { this.withUnverifiedDocument = withUnverifiedDocument; }

    public long getWithoutEmbeddings() { return withoutEmbeddings; }
    public void setWithoutEmbeddings(long withoutEmbeddings) { this.withoutEmbeddings = withoutEmbeddings; }

    public long getNeedingReview() { return needingReview; }
    public void setNeedingReview(long needingReview) { this.needingReview = needingReview; }

    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }
}
