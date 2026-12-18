import type{ HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { IonButton, IonContent, IonInput, IonText } from '@ionic/angular';

import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, IonContent, IonInput, IonButton, IonText],
  template: `
    <ion-content class="ion-padding">
      <h2 style="color:#3b4fd8;font-style:italic;font-weight:600">INICIAR SESION CON:</h2>
      <ion-input label="Login:" labelPlacement="stacked" fill="outline" maxlength="15"
                 placeholder="Ingrese login." [(ngModel)]="username"></ion-input>
      <ion-input class="ion-margin-top" label="Password:" labelPlacement="stacked" fill="outline"
                 type="password" placeholder="Ingrese su password." [(ngModel)]="password"
                 (keyup.enter)="entrar()"></ion-input>
      @if (error()) { <ion-text color="danger"><p>{{ error() }}</p></ion-text> }
      <div class="ion-text-center ion-margin-top">
        <ion-button (click)="entrar()" [disabled]="cargando()">Ingresar</ion-button>
      </div>
    </ion-content>`
})
export class LoginPage {
  private auth = inject(AuthService);
  private router = inject(Router);
  username = '';
  password = '';
  cargando = signal(false);
  error = signal('');

  entrar(): void {
    if (!this.username || !this.password) { this.error.set('Ingrese login y password'); return; }
    this.cargando.set(true);
    this.error.set('');
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.router.navigateByUrl('/prestamos', { replaceUrl: true }),
      error: (e: HttpErrorResponse) => {
        this.cargando.set(false);
        this.error.set(e.error?.mensaje ?? 'No se pudo conectar con el servidor');
      }
    });
  }
}