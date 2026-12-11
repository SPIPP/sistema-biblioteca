import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { NavegacionService } from '../../../core/services/navegacion.service';

@Component({
  selector: 'app-sidebar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.css'
})
export class SidebarComponent {

  protected navegacion = inject(NavegacionService);

  menuAbierto = signal<number | null>(null);

  alternarMenu(codm: number): void {
    this.menuAbierto.update(actual => actual === codm ? null : codm);
  }
}