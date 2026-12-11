import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Autor } from '../autor.model';
import { AutorService } from '../autor.service';

@Component({
  selector: 'app-autor-detail',
  imports: [RouterLink],
  templateUrl: './autor-detail.component.html'
})
export class AutorDetailComponent implements OnInit {

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private autorService = inject(AutorService);

  autor = signal<Autor | null>(null);

  ngOnInit(): void {
    const coda = Number(this.route.snapshot.paramMap.get('coda'));

    this.autorService.obtener(coda).subscribe({
      next: autor => this.autor.set(autor),
      error: () => this.router.navigateByUrl('/aut') // el aviso ya lo mostró el interceptor
    });
  }

  etiquetaGenero(genero: string | null): string {
    if (genero === 'M') {
      return 'Masculino';
    }
    return genero === 'F' ? 'Femenino' : 'No especificado';
  }

  imprimir(): void {
    window.print();
  }
}