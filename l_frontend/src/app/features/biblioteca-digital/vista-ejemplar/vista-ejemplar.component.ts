import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { BibliotecaDigitalService } from '../biblioteca-digital.service';


@Component({
  selector: 'app-vista-ejemplar',
  imports: [RouterLink],
  templateUrl: './vista-ejemplar.component.html'
})
export class VistaEjemplarComponent implements OnInit, OnDestroy {

  private route = inject(ActivatedRoute);
  private sanitizer = inject(DomSanitizer);
  private bibliotecaService = inject(BibliotecaDigitalService);

  url = signal<SafeResourceUrl | null>(null);
  cargando = signal(true);

  private urlObjeto: string | null = null;

  ngOnInit(): void {
    const codt = Number(this.route.snapshot.paramMap.get('codt'));

    // Se pide como Blob y se incrusta con una URL local: así no depende de las cabeceras
    // anti-iframe de la API (X-Frame-Options) ni abre otra pestaña
    this.bibliotecaService.documento(codt).subscribe({
      next: archivo => {
        this.urlObjeto = URL.createObjectURL(new Blob([archivo], { type: 'application/pdf' }));
        this.url.set(this.sanitizer.bypassSecurityTrustResourceUrl(this.urlObjeto));
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false) // el aviso de error ya lo muestra el interceptor
    });
  }

  ngOnDestroy(): void {
    if (this.urlObjeto) {
      URL.revokeObjectURL(this.urlObjeto);
    }
  }
}