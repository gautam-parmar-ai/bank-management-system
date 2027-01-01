import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { findButton } from '../testing';
import { AuditLog } from './audit-log';

describe('AuditLog', () => {
  it('shows who did what, one page at a time', async () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(AuditLog);
    const http = TestBed.inject(HttpTestingController);

    const entry = (id: number, description: string) => ({
      id,
      username: 'luca',
      action: 'DEPOSIT',
      description,
      timestamp: '2027-01-01T12:00:00',
    });

    http
      .expectOne('/api/admin/audit-logs?page=0&size=20')
      .flush({ content: [entry(2, 'Newest')], number: 0, totalPages: 2, totalElements: 21 });
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('Newest');
    expect(findButton(fixture.nativeElement, 'Previous').disabled).toBe(true);

    findButton(fixture.nativeElement, 'Next').click();
    http
      .expectOne('/api/admin/audit-logs?page=1&size=20')
      .flush({ content: [entry(1, 'Oldest')], number: 1, totalPages: 2, totalElements: 21 });
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('Oldest');
    expect(findButton(fixture.nativeElement, 'Next').disabled).toBe(true);
  });
});
