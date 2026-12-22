import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('frontend');
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  
  salir(): void {
    this.authService.logout();
    void this.router.navigate(['/login']);
  }
}
