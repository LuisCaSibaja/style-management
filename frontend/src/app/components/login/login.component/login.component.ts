import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';

@Component({
  imports: [ReactiveFormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-login.component',
  styleUrl: './login.component.css',
  templateUrl: './login.component.html',
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router); 

  readonly cargando = signal(false);
  readonly error = signal<string | null>(null);

  //Formulario reactivo para el login
  readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required]],
    password: ['', [Validators.required]],
  });

  onSubmit(): void {

    //Si el formulario es inválido, marcar todos los campos como tocados para mostrar los errores
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    //obtiene los valores del form y llama el servcio de autenticación para iniciar sesión
    const { username, password } = this.form.getRawValue();
    this.cargando.set(true);
    this.error.set(null);

    this.authService.login(username.trim(), password).subscribe({
      next: () => {
        this.cargando.set(false);
        //Redirigir al usuario a la página de pedidos después de iniciar sesión correctamente
        void this.router.navigate(['/pedidos']);
      },
      //si pasa algo, mostrar el error en la interfaz de usuario
      error: (err: Error) => {
        this.cargando.set(false);
        this.error.set(err.message);
      }
    });

  }
}
