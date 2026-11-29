import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { urlFoto, usarFotoPorDefecto } from '../../../core/utils/foto.util';
import { PersonalDetalle } from '../personal.model';
import { PersonalService } from '../personal.service';

@Component({
  selector: 'app-personal-detail',
  imports: [RouterLink],
  templateUrl: './personal-detail.component.html'
})
export class PersonalDetailComponent implements OnInit {

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private personalService = inject(PersonalService);

  persona = signal<PersonalDetalle | null>(null);
  readonly urlFoto = urlFoto;
  readonly alFallarFoto = usarFotoPorDefecto;

  ngOnInit(): void {
    const codper = Number(this.route.snapshot.paramMap.get('codper'));

    this.personalService.obtener(codper).subscribe({
      next: detalle => this.persona.set(detalle),
      error: () => this.router.navigateByUrl('/per') // el aviso ya lo mostró el interceptor
    });
  }

  nombreCompleto(p: PersonalDetalle): string {
    return [p.nombre, p.ap, p.am].filter(Boolean).join(' ');
  }

  etiquetaGenero(genero: string): string {
    return genero === 'M' ? 'Masculino' : 'Femenino';
  }

  etiquetaTipo(tipo: string): string {
    return tipo === 'A' ? 'Administrativo' : 'Público';
  }

  imprimir(): void {
    window.print();
  }
}