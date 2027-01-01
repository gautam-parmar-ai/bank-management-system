import { LoginResponse } from './auth.service';
import { IconName } from './icon/icons';

interface MenuItem {
  label: string;
  icon: IconName;
  path: string;
  /** True: highlight only on this exact address, not on the pages below it. */
  exact: boolean;
}

export const MENUS: Record<LoginResponse['role'], MenuItem[]> = {
  EMPLOYEE: [
    { label: 'Dashboard', icon: 'dashboard', path: '/employee', exact: true },
    { label: 'Customers', icon: 'users', path: '/employee/customers', exact: false },
    { label: 'Reports', icon: 'chart', path: '/reports', exact: false },
  ],
  ADMIN: [
    { label: 'Dashboard', icon: 'dashboard', path: '/admin', exact: true },
    { label: 'Employees', icon: 'employees', path: '/admin/employees', exact: false },
    { label: 'Reports', icon: 'chart', path: '/reports', exact: false },
    { label: 'Audit log', icon: 'log', path: '/admin/audit-log', exact: false },
  ],
  CUSTOMER: [{ label: 'My accounts', icon: 'wallet', path: '/customer', exact: false }],
};
