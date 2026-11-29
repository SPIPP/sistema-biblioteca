import { Component, computed, input, output } from '@angular/core';

@Component({
  selector: 'app-paginador',
  templateUrl: './paginador.component.html'
})
export class PaginadorComponent {

  pagina = input.required<number>();        // empieza en 0
  totalPaginas = input.required<number>();
  cambio = output<number>();

  // Números que se muestran (máximo 5, centrados en la página actual)
  paginas = computed(() => {
    const total = this.totalPaginas();
    const inicio = Math.max(0, Math.min(this.pagina() - 2, total - 5));
    const fin = Math.min(inicio + 5, total);
    return Array.from({ length: fin - inicio }, (_, i) => inicio + i);
  });
}