import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { AuthService } from './auth.service';

describe('App', () => {
  beforeEach(() => sessionStorage.clear());

  it('hides the top bar when nobody is logged in', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('header')).toBeNull();
  });

  it('shows the user in the top bar after login', async () => {
    TestBed.inject(AuthService).currentUser.set({ token: 't', username: 'gautam', role: 'ADMIN' });
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('header').textContent).toContain('gautam (ADMIN)');
  });
});
