import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

type LoadState = 'loading' | 'ready' | 'empty' | 'error';

interface GiroVista {
  giroId: string;
  valorUsd: number;
  paisOrigen: string;
  fechaMensaje: string;
  fechaValor: string;
  estado: 'RECIBIDO' | 'ABONADO';
  sePuedeAbonar: boolean;
  ultimoDiaAbono: string;
  valorCop: number;
}

interface PaginaGiros {
  page: number;
  size: number;
  total: number;
  items: GiroVista[];
}

interface ApiError {
  codigo: string;
  mensaje: string;
}

const CUENTAS: Record<string, string[]> = {
  'CL-01': ['AH-1001', 'CC-1002'],
  'CL-02': ['AH-2001'],
};

@Component({
  imports: [FormsModule],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App implements OnInit {
  private readonly http = inject(HttpClient);

  protected readonly clientes = ['CL-01', 'CL-02'];
  protected readonly conceptos = ['REMESA_FAMILIAR', 'SERVICIOS', 'DONACION'];
  protected readonly clienteId = signal('CL-01');
  protected readonly page = signal(0);
  protected readonly size = 10;
  protected readonly total = signal(0);
  protected readonly giros = signal<GiroVista[]>([]);
  protected readonly state = signal<LoadState>('loading');
  protected readonly errorLista = signal('');
  protected readonly seleccionado = signal<GiroVista | null>(null);
  protected readonly cuentaDestino = signal('');
  protected readonly remitente = signal('');
  protected readonly concepto = signal('REMESA_FAMILIAR');
  protected readonly confirmando = signal(false);
  protected readonly errorFormulario = signal('');
  protected readonly enviando = signal(false);
  protected readonly mensajeExito = signal('');

  protected readonly cuentas = computed(() => CUENTAS[this.clienteId()] ?? []);
  protected readonly totalPaginas = computed(() => Math.max(1, Math.ceil(this.total() / this.size)));

  ngOnInit(): void {
    this.cargar();
  }

  protected cambiarCliente(cliente: string): void {
    this.clienteId.set(cliente);
    this.page.set(0);
    this.cerrarFormulario();
    this.cargar();
  }

  protected cargar(): void {
    this.state.set('loading');
    this.errorLista.set('');
    this.http
      .get<PaginaGiros>(`/api/v1/giros?page=${this.page()}&size=${this.size}`, {
        headers: this.headers(),
      })
      .subscribe({
        next: (pagina) => {
          this.total.set(pagina.total);
          this.giros.set(pagina.items ?? []);
          this.state.set(pagina.items?.length ? 'ready' : 'empty');
        },
        error: (err: HttpErrorResponse) => {
          this.state.set('error');
          this.errorLista.set(this.mensajeError(err, 'No se pudieron cargar los giros.'));
        },
      });
  }

  protected paginaAnterior(): void {
    if (this.page() > 0) {
      this.page.update((p) => p - 1);
      this.cargar();
    }
  }

  protected paginaSiguiente(): void {
    if (this.page() + 1 < this.totalPaginas()) {
      this.page.update((p) => p + 1);
      this.cargar();
    }
  }

  protected abrirFormulario(giro: GiroVista): void {
    if (!giro.sePuedeAbonar) {
      return;
    }
    this.seleccionado.set(giro);
    this.cuentaDestino.set(this.cuentas()[0] ?? '');
    this.remitente.set('');
    this.concepto.set('REMESA_FAMILIAR');
    this.confirmando.set(false);
    this.errorFormulario.set('');
    this.mensajeExito.set('');
  }

  protected cerrarFormulario(): void {
    this.seleccionado.set(null);
    this.confirmando.set(false);
    this.errorFormulario.set('');
  }

  protected revisar(): void {
    const error = this.validar();
    if (error) {
      this.errorFormulario.set(error);
      this.confirmando.set(false);
      return;
    }
    this.errorFormulario.set('');
    this.confirmando.set(true);
  }

  protected abonar(): void {
    const giro = this.seleccionado();
    if (!giro) {
      return;
    }
    const error = this.validar();
    if (error) {
      this.errorFormulario.set(error);
      return;
    }
    this.enviando.set(true);
    this.http
      .post(
        `/api/v1/giros/${giro.giroId}/abono`,
        {
          cuentaDestino: this.cuentaDestino(),
          remitente: this.remitente().trim(),
          concepto: this.concepto(),
        },
        { headers: this.headers() },
      )
      .subscribe({
        next: () => {
          this.enviando.set(false);
          this.mensajeExito.set(`El giro ${giro.giroId} quedó abonado.`);
          this.cerrarFormulario();
          this.cargar();
        },
        error: (err: HttpErrorResponse) => {
          this.enviando.set(false);
          this.confirmando.set(false);
          this.errorFormulario.set(this.mensajeError(err, 'No se pudo abonar el giro.'));
        },
      });
  }

  protected validar(): string | null {
    if (!this.cuentaDestino()) {
      return 'Seleccione una cuenta destino.';
    }
    const remitente = this.remitente().trim();
    if (remitente.length < 3 || remitente.length > 100) {
      return 'El remitente debe tener entre 3 y 100 caracteres.';
    }
    if (!this.conceptos.includes(this.concepto())) {
      return 'Seleccione un concepto válido.';
    }
    return null;
  }

  private headers(): HttpHeaders {
    return new HttpHeaders({ 'X-Cliente-Id': this.clienteId() });
  }

  private mensajeError(err: HttpErrorResponse, fallback: string): string {
    const body = err.error as ApiError | string | null;
    if (body && typeof body === 'object' && body.mensaje) {
      return body.mensaje;
    }
    return fallback;
  }
}
