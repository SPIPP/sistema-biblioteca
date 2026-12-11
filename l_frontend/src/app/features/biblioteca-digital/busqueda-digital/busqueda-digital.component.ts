import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { TextoOpciones } from '../../textos/texto.model';
import { BibliotecaDigitalService } from '../biblioteca-digital.service';
import { EjemplarDigital } from '../ejemplar-digital.model';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-busqueda-digital',
  imports: [FormsModule, RouterLink, PaginadorComponent],
  templateUrl: './busqueda-digital.component.html'
})
export class BusquedaDigitalComponent implements OnInit {

  private bibliotecaService = inject(BibliotecaDigitalService);

  titulo = '';
  autor = '';
  coda = 0;
  code = 0;
  codtipo = 0;

  opciones = signal<TextoOpciones | null>(null);
  resultado = signal<Pagina<EjemplarDigital> | null>(null);

  ngOnInit(): void {
    this.bibliotecaService.opciones().subscribe({
      next: opciones => this.opciones.set(opciones),
      error: () => undefined // el aviso de error ya lo muestra el interceptor
    });
    this.irAPagina(0);
  }

  buscar(): void {
    this.irAPagina(0);
  }

  onCambioArea(coda: number): void {
    this.coda = coda;
    this.buscar();
  }

  onCambioEditorial(code: number): void {
    this.code = code;
    this.buscar();
  }

  onCambioTipo(codtipo: number): void {
    this.codtipo = codtipo;
    this.buscar();
  }

  irAPagina(pagina: number): void {
    this.bibliotecaService
      .buscar({
        titulo: this.titulo,
        autor: this.autor,
        code: this.code,
        coda: this.coda,
        codtipo: this.codtipo,
        pagina
      })
      .subscribe({
        next: respuesta => {
          const ultima = Math.max(respuesta.totalPaginas - 1, 0);
          if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
            this.irAPagina(ultima);
            return;
          }
          this.resultado.set(respuesta);
        },
        error: () => undefined
      });
  }

  // Segunda línea de cada resultado: Autor, Editorial, fecha, Área, Tipo
  lineaDetalle(e: EjemplarDigital): string {
    return [e.autores, e.editorial, this.formatearFecha(e.fechapub), e.area, e.tipos]
      .filter(dato => !!dato)
      .join(', ');
  }
  private formatearFecha(fecha: string | null): string {
    if (!fecha) {
      return '';
    }
    const [anio, mes, dia] = fecha.split('-');
    return `${dia}/${mes}/${anio}`;
  }
}