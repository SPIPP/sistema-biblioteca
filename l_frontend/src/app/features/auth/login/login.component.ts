import { Component, input, output, signal, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder } from '@angular/forms';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {

  visible = input(false);
  cerrar = output<void>();

  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private notificationService = inject(NotificationService);

  cargando = signal(false);

  form = this.fb.nonNullable.group({
    username: [''],
    password: ['']
  });

  onSubmit(): void {
    const { username, password } = this.form.getRawValue();
    const usuarioVacio = username.trim() === '';
    const passwordVacio = password.trim() === '';

    if (usuarioVacio && passwordVacio) {
      this.notificationService.mostrarError('Debe ingresar el usuario y la contraseña');
      return;
    }
    if (passwordVacio) {
      this.notificationService.mostrarError('Debe ingresar la contraseña');
      return;
    }
    if (usuarioVacio) {
      this.notificationService.mostrarError('Debe ingresar el usuario');
      return;
    }

    this.cargando.set(true);
    this.authService.login({ username, password }).subscribe({
      next: () => {
        this.cargando.set(false);
        this.form.reset();
        this.cerrar.emit();
      },
      error: () => this.cargando.set(false)
    });
  }

  onCancelar(): void {
    this.form.reset();
    this.cerrar.emit();
  }
}