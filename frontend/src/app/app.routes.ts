import { Routes } from '@angular/router';

import { AdminHome } from './admin-home/admin-home';
import { AuditLog } from './audit-log/audit-log';
import { CustomerAccount } from './customer-account/customer-account';
import { CustomerDetail } from './customer-detail/customer-detail';
import { CustomerHome } from './customer-home/customer-home';
import { CustomerList } from './customer-list/customer-list';
import { EmployeeAccount } from './employee-account/employee-account';
import { EmployeeHome } from './employee-home/employee-home';
import { EmployeeList } from './employee-list/employee-list';
import { guestGuard } from './guest.guard';
import { Login } from './login/login';
import { Register } from './register/register';
import { Reports } from './reports/reports';
import { roleGuard } from './role.guard';

const customerOnly = { canActivate: [roleGuard], data: { roles: ['CUSTOMER'] } };
const employeeOnly = { canActivate: [roleGuard], data: { roles: ['EMPLOYEE'] } };
const adminOnly = { canActivate: [roleGuard], data: { roles: ['ADMIN'] } };
const staffOnly = { canActivate: [roleGuard], data: { roles: ['EMPLOYEE', 'ADMIN'] } };

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: Login, canActivate: [guestGuard] },
  { path: 'register', component: Register, canActivate: [guestGuard] },

  { path: 'customer', component: CustomerHome, ...customerOnly },
  { path: 'customer/accounts/:id', component: CustomerAccount, ...customerOnly },

  { path: 'employee', component: EmployeeHome, ...employeeOnly },
  { path: 'employee/customers', component: CustomerList, ...employeeOnly },
  { path: 'employee/customers/:id', component: CustomerDetail, ...employeeOnly },
  { path: 'employee/accounts/:id', component: EmployeeAccount, ...employeeOnly },

  { path: 'admin', component: AdminHome, ...adminOnly },
  { path: 'admin/employees', component: EmployeeList, ...adminOnly },
  { path: 'admin/audit-log', component: AuditLog, ...adminOnly },

  { path: 'reports', component: Reports, ...staffOnly },

  // Any other address
  { path: '**', redirectTo: 'login' },
];
