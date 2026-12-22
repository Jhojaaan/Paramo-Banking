import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';

type HealthState = 'loading' | 'up' | 'error';

@Component({
  imports: [],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App implements OnInit {
  private readonly http = inject(HttpClient);

  protected readonly state = signal<HealthState>('loading');
  protected readonly detail = signal('Consultando el servidor…');

  ngOnInit(): void {
    this.checkHealth();
  }

  protected checkHealth(): void {
    this.state.set('loading');
    this.detail.set('Consultando el servidor…');

    this.http.get<{ status: string }>('/api/v1/health').subscribe({
      next: (body) => {
        if (body?.status === 'UP') {
          this.state.set('up');
          this.detail.set('El backend respondió UP.');
          return;
        }
        this.state.set('error');
        this.detail.set('El backend respondió, pero el estado no es UP.');
      },
      error: () => {
        this.state.set('error');
        this.detail.set('No se pudo contactar /api/v1/health. ¿Está el backend en el puerto 8080?');
      },
    });
  }
}
