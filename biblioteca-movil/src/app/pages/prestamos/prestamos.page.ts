import { DatePipe } from '@angular/common';
import type{ HttpErrorResponse } from '@angular/common/http';
import { Component, type OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import {
  IonAccordion, IonAccordionGroup, IonButton, IonButtons, IonContent, IonHeader,
  IonItem, IonLabel, IonText, IonTitle, IonToolbar
} from '@ionic/angular';

import { AuthService } from '../../core/auth.service';
import {type Prestamo, TIPOS_PRESTAMO } from '../../core/models';
import { PrestamoService } from '../../core/prestamo.service';

@Component({
  selector: 'app-prestamos',
  standalone: true,
  imports: [DatePipe, IonHeader, IonToolbar, IonTitle, IonButtons, IonButton, IonContent,
            IonAccordionGroup, IonAccordion, IonItem, IonLabel, IonText],
  template: `
    <ion-header>
      <ion-toolbar>
        <ion-title>Lista Préstamos</ion-title>
        <ion-buttons slot="end"><ion-button (click)="salir()">Salir</ion-button></ion-buttons>
      </ion-toolbar>
    </ion-header>
    <ion-content>
      @if (error()) {
        <ion-text color="danger"><p class="ion-padding">{{ error() }}</p></ion-text>
      } @else if (!cargando() && prestamos().length === 0) {
        <p class="ion-padding">No tiene préstamos registrados.</p>
      }
      <ion-accordion-group>
        @for (p of prestamos(); track p.codp) {
          <ion-accordion [value]="p.codp">
            <ion-item slot="header">
              <ion-label>
                <h2>Préstamo {{ p.codp }}@if (p.estado === 0) { (Anulado) }</h2>
                <p>{{ tipos[p.tipopres] }} · {{ p.fini | date:'dd/MM/yyyy' }} al {{ p.ffin | date:'dd/MM/yyyy' }}</p>
                <p>Registrado: {{ p.fecha | date:'dd/MM/yyyy' }} por {{ p.registradoPor }}</p>
              </ion-label>
            </ion-item>
            <div slot="content" class="ion-padding-start">
              @for (e of p.ejemplares; track e.codinv) {
                <ion-item lines="none">
                  <ion-label>- {{ e.titulo }}
                    <p>Ej. {{ e.codinv }} · {{ e.estado === 1 ? 'Prestado' : 'Devuelto' }}</p>
                  </ion-label>
                </ion-item>
              }
            </div>
          </ion-accordion>
        }
      </ion-accordion-group>
    </ion-content>`
})
export class PrestamosPage implements OnInit {
  private svc = inject(PrestamoService);
  private auth = inject(AuthService);
  private router = inject(Router);
  readonly tipos = TIPOS_PRESTAMO;
  prestamos = signal<Prestamo[]>([]);
  cargando = signal(true);
  error = signal('');

  ngOnInit(): void {
    this.svc.misPrestamos().subscribe({
      next: lista => { this.prestamos.set(lista); this.cargando.set(false); },
      error: (e: HttpErrorResponse) => {
        this.cargando.set(false);
        if (e.status === 401) { this.auth.limpiar(); this.irLogin(); }
        else { this.error.set('No se pudieron cargar los préstamos'); }
      }
    });
  }
salir(): void { this.auth.logout().subscribe({ complete: () => this.irLogin(), error: () => this.irLogin() }); }
private irLogin(): void { this.router.navigateByUrl('/login', { replaceUrl: true }); }
}