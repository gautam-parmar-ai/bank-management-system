import { LoginResponse } from './auth.service';

interface MenuItem {
  label: string;
  path: string;
  /** True: highlight only on this exact address, not on the pages below it. */
  exact: boolean;
}

export const MENUS: Record<LoginResponse['role'], MenuItem[]> = {
  EMPLOYEE: [
    { label: 'Dashboard', path: '/employee', exact: true },
    { label: 'Customers', path: '/employee/customers', exact: false },
    { label: 'Reports', path: '/reports', exact: false },
  ],
  ADMIN: [
    { label: 'Dashboard', path: '/admin', exact: true },
    { label: 'Employees', path: '/admin/employees', exact: false },
    { label: 'Reports', path: '/reports', exact: false },
    { label: 'Audit log', path: '/admin/audit-log', exact: false },
  ],
  CUSTOMER: [{ label: 'My accounts', path: '/customer', exact: false }],
};
