import { Routes } from '@angular/router';
import { Login } from './login/login';

import { AdminHome } from './admin-home/admin-home';
import { CustomerDetail } from './customer-detail/customer-detail';
import { CustomerHome } from './customer-home/customer-home';
import { CustomerList } from './customer-list/customer-list';
import { EmployeeHome } from './employee-home/employee-home';
import { EmployeeList } from './employee-list/employee-list';
import { Register } from './register/register';
import { roleGuard } from './role.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  {
    path: 'customer',
    component: CustomerHome,
    canActivate: [roleGuard],
    data: { role: 'CUSTOMER' },
  },
  {
    path: 'employee',
    component: EmployeeHome,
    canActivate: [roleGuard],
    data: { role: 'EMPLOYEE' },
  },
  {
    path: 'employee/customers',
    component: CustomerList,
    canActivate: [roleGuard],
    data: { role: 'EMPLOYEE' },
  },
  {
    path: 'employee/customers/:id',
    component: CustomerDetail,
    canActivate: [roleGuard],
    data: { role: 'EMPLOYEE' },
  },
  { path: 'admin', component: AdminHome, canActivate: [roleGuard], data: { role: 'ADMIN' } },
  {
    path: 'admin/employees',
    component: EmployeeList,
    canActivate: [roleGuard],
    data: { role: 'ADMIN' },
  },
];
