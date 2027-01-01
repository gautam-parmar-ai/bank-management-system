import { Component } from '@angular/core';
import { BankOverview } from '../bank-overview/bank-overview';

@Component({
  imports: [BankOverview],
  selector: 'app-admin-home',
  styleUrl: '../form-page.css',
  templateUrl: './admin-home.html',
})
export class AdminHome {}
