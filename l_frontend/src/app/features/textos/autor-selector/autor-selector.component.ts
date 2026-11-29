import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AutorOpcion } from '../texto.model';
import { TextoService } from '../texto.service';

@Component({
  selector: 'app-autor-selector',
  imports: [FormsModule],
  templateUrl: './autor-selector.component.html'
})
export class AutorSelectorComponent implements OnInit {

  yaAgregados = input<number[]>([]); // códigos de los autores que el texto ya tiene
  agregado = output<AutorOpcion>();
  cerrar = output<void>();

  private textoService = inject(TextoService);

  filtro = '';
  resultados = signal<AutorOpcion[]>([]);

  ngOnInit(): void {
    this.buscar();
  }

  buscar(): void {
    this.textoService.buscarAutores(this.filtro).subscribe({
      next: resultados => this.resultados.set(resultados),
      error: () => undefined // el aviso de error ya lo muestra el interceptor
    });
  }

  yaEsta(coda: number): boolean {
    return this.yaAgregados().includes(coda);
  }
}