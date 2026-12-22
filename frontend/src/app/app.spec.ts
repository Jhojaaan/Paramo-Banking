import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { App } from './app';

const pagina = {
  page: 0,
  size: 10,
  total: 1,
  items: [
    {
      giroId: 'G-301',
      valorUsd: 250,
      paisOrigen: 'España',
      fechaMensaje: '2026-12-04',
      fechaValor: '2026-12-08',
      estado: 'RECIBIDO',
      sePuedeAbonar: true,
      ultimoDiaAbono: '2027-02-06',
      valorCop: 940876,
    },
  ],
};

describe('App', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('muestra la lista de giros', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    httpMock.expectOne('/api/v1/giros?page=0&size=10').flush(pagina);
    fixture.detectChanges();
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Mis giros');
    expect(compiled.textContent).toContain('G-301');
    expect(compiled.textContent).not.toContain('JOSE IGNACIO');
  });

  it('muestra vacío cuando no hay giros', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    httpMock.expectOne('/api/v1/giros?page=0&size=10').flush({ page: 0, size: 10, total: 0, items: [] });
    fixture.detectChanges();
    await fixture.whenStable();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('No hay giros');
  });

  it('muestra error y permite reintentar', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    httpMock.expectOne('/api/v1/giros?page=0&size=10').flush(
      { codigo: 'NO_AUTENTICADO', mensaje: 'Debe indicar un cliente válido en el encabezado X-Cliente-Id.' },
      { status: 401, statusText: 'Unauthorized' },
    );
    fixture.detectChanges();
    await fixture.whenStable();
    expect((fixture.nativeElement as HTMLElement).querySelector('[role="alert"]')?.textContent).toContain('cliente');
  });

  it('valida el remitente y conserva lo escrito si el abono falla', async () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    fixture.detectChanges();
    httpMock.expectOne('/api/v1/giros?page=0&size=10').flush(pagina);
    fixture.detectChanges();

    app['abrirFormulario'](pagina.items[0] as never);
    app['remitente'].set('AB');
    app['revisar']();
    expect(app['errorFormulario']()).toContain('3 y 100');

    app['remitente'].set('Jose Ignacio Munoz Pena');
    app['revisar']();
    app['abonar']();
    const req = httpMock.expectOne('/api/v1/giros/G-301/abono');
    req.flush(
      { codigo: 'REMITENTE_NO_COINCIDE', mensaje: 'El nombre escrito no coincide con el del giro.' },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();
    expect(app['remitente']()).toBe('Jose Ignacio Munoz Pena');
    expect(app['errorFormulario']()).toContain('no coincide');
    expect(app['errorFormulario']()).not.toContain('JOSE IGNACIO');
  });
});
