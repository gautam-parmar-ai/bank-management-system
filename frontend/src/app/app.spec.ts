import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { AuthService } from './auth.service';

describe('App', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
  });

  async function openAppAs(role: 'ADMIN' | 'EMPLOYEE' | 'CUSTOMER') {
    TestBed.inject(AuthService).currentUser.set({ token: 't', username: 'gautam', role });
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('hides the top bar and menu when nobody is logged in', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('header')).toBeNull();
    expect(fixture.nativeElement.querySelector('nav')).toBeNull();
  });

  it('shows the user in the top bar after login', async () => {
    const page = await openAppAs('ADMIN');
    expect(page.querySelector('header')?.textContent).toContain('gautam (ADMIN)');
  });

  it('shows the Customers link to employees', async () => {
    const page = await openAppAs('EMPLOYEE');
    expect(page.querySelector('nav')?.textContent).toContain('Customers');
  });

  it('hides the Customers link from customers', async () => {
    const page = await openAppAs('CUSTOMER');
    expect(page.querySelector('nav')?.textContent).not.toContain('Customers');
  });
});
