import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Page } from './page';

export interface AuditEntry {
  id: number;
  username: string;
  action: string;
  description: string;
  timestamp: string;
}

@Injectable({ providedIn: 'root' })
export class AuditLogService {
  private readonly http = inject(HttpClient);

  getEntries(page: number) {
    return this.http.get<Page<AuditEntry>>('/api/admin/audit-logs', {
      params: { page, size: 20 },
    });
  }
}
