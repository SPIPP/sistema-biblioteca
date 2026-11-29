import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TextoDetalle } from '../texto.model';
import { TextoService } from '../texto.service';

@Component({
  selector: 'app-texto-detail',
  imports: [RouterLink, DatePipe],
  templateUrl: './texto-detail.component.html'
})
export class TextoDetailComponent implements OnInit {

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private textoService = inject(TextoService);

  texto = signal<TextoDetalle | null>(null);

  ngOnInit(): void {
    const codt = Number(this.route.snapshot.paramMap.get('codt'));

    this.textoService.obtener(codt).subscribe({
      next: texto => this.texto.set(texto),
      error: () => this.router.navigateByUrl('/tex') // el aviso ya lo mostró el interceptor
    });
  }

  descargarDocumento(texto: TextoDetalle): void {
    this.textoService.descargarDocumento(texto.codt).subscribe({
      next: archivo => {
        const url = URL.createObjectURL(archivo);
        const enlace = document.createElement('a');
        enlace.href = url;
        enlace.download = texto.titulo.replace(/[\\/:*?"<>|]/g, '_') + '.pdf';
        enlace.click();
        URL.revokeObjectURL(url);
      },
      error: () => undefined // el aviso de error ya lo muestra el interceptor
    });
  }

  imprimir(): void {
    window.print();
  }
}