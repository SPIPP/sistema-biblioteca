import { DatePipe, DOCUMENT } from '@angular/common';
import { Component, ElementRef, OnInit, inject, input, output, signal, viewChild } from '@angular/core';
import { PrestamoComprobante, TIPOS_PRESTAMO } from '../prestamo.model';
import { PrestamoService } from '../prestamo.service';

@Component({
  selector: 'app-prestamo-comprobante',
  imports: [DatePipe],
  templateUrl: './prestamo-comprobante.component.html'
})
export class PrestamoComprobanteComponent implements OnInit {

  codp = input.required<number>();
  cerrar = output<void>();

  private prestamoService = inject(PrestamoService);
  private doc = inject(DOCUMENT);
  private contenido = viewChild<ElementRef<HTMLElement>>('contenido');

  readonly tiposPrestamo = TIPOS_PRESTAMO;
  comprobante = signal<PrestamoComprobante | null>(null);

  ngOnInit(): void {
    this.prestamoService.comprobante(this.codp()).subscribe({
      next: comprobante => this.comprobante.set(comprobante),
      error: () => this.cerrar.emit() // el aviso de error ya lo muestra el interceptor
    });
  }

  // Se imprime desde un iframe oculto para que salga solo el comprobante y no el resto de la app
  imprimir(): void {
    const contenido = this.contenido()?.nativeElement;
    if (!contenido) {
      return;
    }

    const estilos = Array.from(this.doc.querySelectorAll('link[rel="stylesheet"], style'))
      .map(nodo => nodo.outerHTML)
      .join('');

    const iframe = this.doc.createElement('iframe');
    iframe.style.cssText = 'position:fixed;right:0;bottom:0;width:0;height:0;border:0;';
    iframe.srcdoc = `<!DOCTYPE html><html><head><meta charset="utf-8">
      <title>Comprobante de Préstamo</title>${estilos}</head>
      <body class="p-4">${contenido.innerHTML}</body></html>`;
    iframe.onload = () => {
      const ventana = iframe.contentWindow;
      if (!ventana) {
        iframe.remove();
        return;
      }
      ventana.onafterprint = () => iframe.remove();
      ventana.focus();
      ventana.print();
    };
    this.doc.body.appendChild(iframe);
  }
}