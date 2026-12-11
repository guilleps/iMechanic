import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { URLS } from '../../core/routing/app-paths';
import { IconComponent, IconName } from '../../shared/ui/icon.component';

interface Feature {
  icon: IconName;
  title: string;
  text: string;
}

/** Página de presentación para visitantes. */
@Component({
  selector: 'app-landing-page',
  imports: [RouterLink, IconComponent],
  templateUrl: './landing.page.html',
})
export class LandingPage {
  protected readonly urls = URLS;
  protected readonly year = new Date().getFullYear();

  protected readonly features: Feature[] = [
    {
      icon: 'clipboard',
      title: 'Órdenes de trabajo',
      text: 'Registra el vehículo, elige los servicios y asigna al mecánico con menos carga.',
    },
    {
      icon: 'tool',
      title: 'Checklist por servicio',
      text: 'Cada mecánico marca sus pasos y sube fotos del trabajo desde el celular.',
    },
    {
      icon: 'car',
      title: 'Seguimiento para el cliente',
      text: 'Tus clientes ven el avance de su vehículo y reciben un aviso cuando está listo.',
    },
  ];
}
