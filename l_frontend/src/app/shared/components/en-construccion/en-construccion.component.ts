import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-en-construccion',
  templateUrl: './en-construccion.component.html'
})
export class EnConstruccionComponent {
  protected router = inject(Router);
}