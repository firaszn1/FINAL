import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CandidateService, DiagnosticsResponse, IntegrityIssueResponse } from '../../services/candidate.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-admin-diagnostics',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="diag-page">
      <div class="diag-header">
        <h1>System Diagnostics</h1>
        <div class="header-actions">
          <button class="action-btn" (click)="refresh()" [disabled]="loading">
            {{ loading ? 'Loading...' : 'Refresh' }}
          </button>
          <button class="action-btn warn" (click)="verifyAlfresco()" [disabled]="verifying">
            {{ verifying ? 'Verifying...' : 'Verify Alfresco References' }}
          </button>
        </div>
      </div>

      @if (diagnostics) {
        <div class="stats-grid">
          <div class="stat-card">
            <span class="stat-label">Total Candidates</span>
            <span class="stat-value">{{ diagnostics.totalCandidates }}</span>
          </div>
          <div class="stat-card active">
            <span class="stat-label">CV Active</span>
            <span class="stat-value">{{ diagnostics.withActiveDocument }}</span>
          </div>
          <div class="stat-card warn">
            <span class="stat-label">CV Missing</span>
            <span class="stat-value">{{ diagnostics.withMissingDocument }}</span>
          </div>
          <div class="stat-card error">
            <span class="stat-label">CV Legacy Missing</span>
            <span class="stat-value">{{ diagnostics.withLegacyMissingDocument }}</span>
          </div>
          <div class="stat-card muted">
            <span class="stat-label">CV Unverified</span>
            <span class="stat-value">{{ diagnostics.withUnverifiedDocument }}</span>
          </div>
          <div class="stat-card warn">
            <span class="stat-label">No Embeddings</span>
            <span class="stat-value">{{ diagnostics.withoutEmbeddings }}</span>
          </div>
          <div class="stat-card warn">
            <span class="stat-label">Needing Review</span>
            <span class="stat-value">{{ diagnostics.needingReview }}</span>
          </div>
        </div>
        <p class="checked-at">Last checked: {{ diagnostics.checkedAt | date:'medium' }}</p>
      }

      @if (issues.length > 0) {
        <div class="issues-section">
          <h2>Integrity Issues ({{ issues.length }})</h2>
          <table class="issues-table">
            <thead>
              <tr>
                <th>Candidate</th>
                <th>Document State</th>
                <th>Issues</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              @for (issue of issues; track issue.candidateId) {
                <tr>
                  <td>{{ issue.candidateName || '(unnamed)' }}</td>
                  <td>
                    <span class="state-badge" [class]="stateBadgeClass(issue.documentState)">
                      {{ issue.documentState || 'UNKNOWN' }}
                    </span>
                  </td>
                  <td>
                    <ul class="issue-list">
                      @for (i of issue.issues; track i) {
                        <li>{{ i }}</li>
                      }
                    </ul>
                  </td>
                  <td>
                    <button class="small-btn" (click)="reprocess(issue)" [disabled]="reprocessingId === issue.candidateId">
                      {{ reprocessingId === issue.candidateId ? '...' : 'Reprocess' }}
                    </button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      } @else if (diagnostics && issues.length === 0) {
        <div class="all-ok">All candidates pass integrity checks.</div>
      }
    </div>
  `,
  styles: [`
    :host {
      display: block;
      --surface: rgba(255,255,255,0.05);
      --border: rgba(255,255,255,0.08);
      --text: #e5eef8;
      --heading: #f8fafc;
      --muted: #94a3b8;
      --accent: #4f46e5;
    }
    :host-context(.light-theme-root) {
      --surface: rgba(255,255,255,0.78);
      --border: rgba(15,23,42,0.08);
      --text: #1e293b;
      --heading: #0f172a;
      --muted: #64748b;
    }
    .diag-page { display: flex; flex-direction: column; gap: 24px; color: var(--text); }
    .diag-header { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; }
    .diag-header h1 { margin: 0; font-size: 24px; color: var(--heading); }
    .header-actions { display: flex; gap: 10px; }
    .action-btn {
      padding: 10px 18px; border-radius: 12px; border: 1px solid var(--border);
      background: var(--surface); color: var(--text); cursor: pointer; font-weight: 700; font-size: 13px;
      transition: 0.2s ease;
    }
    .action-btn:hover:not(:disabled) { transform: translateY(-1px); }
    .action-btn:disabled { opacity: 0.5; cursor: not-allowed; }
    .action-btn.warn { color: #fef3c7; border-color: rgba(245,158,11,0.3); background: rgba(245,158,11,0.12); }
    .stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); gap: 14px; }
    .stat-card {
      padding: 18px; border-radius: 16px; border: 1px solid var(--border);
      background: var(--surface); display: flex; flex-direction: column; gap: 6px;
    }
    .stat-card.active { border-color: rgba(34,197,94,0.3); }
    .stat-card.warn   { border-color: rgba(245,158,11,0.3); }
    .stat-card.error  { border-color: rgba(239,68,68,0.3); }
    .stat-card.muted  { border-color: var(--border); }
    .stat-label { font-size: 12px; font-weight: 700; color: var(--muted); text-transform: uppercase; letter-spacing: 0.05em; }
    .stat-value { font-size: 28px; font-weight: 900; color: var(--heading); }
    .checked-at { font-size: 12px; color: var(--muted); margin: 0; }
    .issues-section h2 { margin: 0 0 14px; font-size: 18px; color: var(--heading); }
    .issues-table { width: 100%; border-collapse: collapse; font-size: 13px; }
    .issues-table th {
      text-align: left; padding: 10px 14px; font-size: 11px; font-weight: 800;
      text-transform: uppercase; letter-spacing: 0.06em; color: var(--muted);
      border-bottom: 1px solid var(--border);
    }
    .issues-table td { padding: 12px 14px; border-bottom: 1px solid var(--border); vertical-align: top; }
    .issue-list { margin: 0; padding-left: 16px; }
    .issue-list li { margin-bottom: 3px; }
    .state-badge {
      display: inline-block; padding: 3px 10px; border-radius: 999px;
      font-size: 11px; font-weight: 800;
    }
    .state-badge.active         { color: #bbf7d0; background: rgba(34,197,94,0.15); border: 1px solid rgba(34,197,94,0.25); }
    .state-badge.missing        { color: #fde68a; background: rgba(245,158,11,0.15); border: 1px solid rgba(245,158,11,0.25); }
    .state-badge.legacy-missing { color: #fca5a5; background: rgba(239,68,68,0.15); border: 1px solid rgba(239,68,68,0.25); }
    .state-badge.unverified     { color: var(--muted); background: var(--surface); border: 1px solid var(--border); }
    .small-btn {
      padding: 6px 12px; border-radius: 9px; border: 1px solid var(--border);
      background: var(--surface); color: var(--text); cursor: pointer; font-size: 12px; font-weight: 700;
    }
    .small-btn:disabled { opacity: 0.5; cursor: not-allowed; }
    .all-ok {
      padding: 20px; border-radius: 16px; text-align: center; font-weight: 700;
      color: #bbf7d0; background: rgba(34,197,94,0.1); border: 1px solid rgba(34,197,94,0.2);
    }
  `]
})
export class AdminDiagnosticsComponent {
  private candidateService = inject(CandidateService);
  private toastService = inject(ToastService);

  diagnostics: DiagnosticsResponse | null = null;
  issues: IntegrityIssueResponse[] = [];
  loading = false;
  verifying = false;
  reprocessingId: string | null = null;

  ngOnInit(): void {
    this.refresh();
  }

  refresh(): void {
    this.loading = true;
    this.candidateService.getDiagnostics().subscribe({
      next: (d) => {
        this.diagnostics = d;
        this.loadIntegrityReport();
      },
      error: () => {
        this.loading = false;
        this.toastService.show('Diagnostics failed', 'Could not load diagnostics.', 'error');
      }
    });
  }

  private loadIntegrityReport(): void {
    this.candidateService.getIntegrityReport().subscribe({
      next: (issues) => {
        this.issues = issues;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.toastService.show('Integrity report failed', 'Could not load integrity report.', 'error');
      }
    });
  }

  verifyAlfresco(): void {
    this.verifying = true;
    this.candidateService.verifyAlfrescoReferences().subscribe({
      next: (res) => {
        this.verifying = false;
        this.toastService.show('Verification complete', res.message, 'success');
        this.refresh();
      },
      error: () => {
        this.verifying = false;
        this.toastService.show('Verification failed', 'Could not verify Alfresco references.', 'error');
      }
    });
  }

  reprocess(issue: IntegrityIssueResponse): void {
    this.reprocessingId = issue.candidateId;
    this.candidateService.reprocessCandidate(issue.candidateId).subscribe({
      next: () => {
        this.reprocessingId = null;
        this.toastService.show('Reprocessed', `${issue.candidateName || 'Candidate'} was reprocessed.`, 'success');
        this.refresh();
      },
      error: (err) => {
        this.reprocessingId = null;
        this.toastService.show('Reprocess failed', err?.error?.message || 'Could not reprocess candidate.', 'error');
      }
    });
  }

  stateBadgeClass(state: string | null): string {
    switch (state) {
      case 'ACTIVE':         return 'state-badge active';
      case 'MISSING':        return 'state-badge missing';
      case 'LEGACY_MISSING': return 'state-badge legacy-missing';
      default:               return 'state-badge unverified';
    }
  }
}
