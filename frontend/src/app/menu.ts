import { LoginResponse } from './auth.service';

interface MenuItem {
  label: string;
  path: string;
}

export const MENUS: Record<LoginResponse['role'], MenuItem[]> = {
  EMPLOYEE: [
    { label: 'Dashboard', path: '/employee' },
    { label: 'Customers', path: '/employee/customers' },
  ],
  ADMIN: [
    { label: 'Dashboard', path: '/admin' },
    { label: 'Employees', path: '/admin/employees' },
  ],
  CUSTOMER: [{ label: 'Dashboard', path: '/customer' }],
};
