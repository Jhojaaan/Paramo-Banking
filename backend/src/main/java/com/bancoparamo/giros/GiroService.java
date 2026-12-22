package com.bancoparamo.giros;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import reactor.core.publisher.Mono;

@Service
public class GiroService {

	private static final Set<String> CONCEPTOS = Set.of("REMESA_FAMILIAR", "SERVICIOS", "DONACION");

	private final GiroRepository giroRepository;
	private final TasaCompraRepository tasaCompraRepository;
	private final TasaCatalogo tasaCatalogo;
	private final AbonoRepository abonoRepository;
	private final CuentaRepository cuentaRepository;
	private final CalculadoraPesos calculadoraPesos;
	private final DisponibilidadAbono disponibilidadAbono;
	private final RemitenteMatcher remitenteMatcher;
	private final DatabaseClient databaseClient;
	private final Clock clock;

	public GiroService(
			GiroRepository giroRepository,
			TasaCompraRepository tasaCompraRepository,
			TasaCatalogo tasaCatalogo,
			AbonoRepository abonoRepository,
			CuentaRepository cuentaRepository,
			CalculadoraPesos calculadoraPesos,
			DisponibilidadAbono disponibilidadAbono,
			RemitenteMatcher remitenteMatcher,
			DatabaseClient databaseClient,
			Clock clock) {
		this.giroRepository = giroRepository;
		this.tasaCompraRepository = tasaCompraRepository;
		this.tasaCatalogo = tasaCatalogo;
		this.abonoRepository = abonoRepository;
		this.cuentaRepository = cuentaRepository;
		this.calculadoraPesos = calculadoraPesos;
		this.disponibilidadAbono = disponibilidadAbono;
		this.remitenteMatcher = remitenteMatcher;
		this.databaseClient = databaseClient;
		this.clock = clock;
	}

	public Mono<PaginaGiros> listar(String clienteId, int page, int size) {
		int pagina = Math.max(page, 0);
		int tamano = size <= 0 ? 10 : Math.min(size, 100);
		LocalDate hoy = LocalDate.now(clock);
		return giroRepository.countByClienteId(clienteId)
				.flatMap(total -> giroRepository
						.findByClienteIdOrderByFechaMensajeDescGiroIdDesc(clienteId, PageRequest.of(pagina, tamano))
						.flatMapSequential(giro -> aVista(giro, hoy), 8)
						.collectList()
						.map(items -> new PaginaGiros(pagina, tamano, total, items)));
	}

	public Mono<GiroVista> vistaDe(String giroId, String clienteId) {
		return giroDelCliente(giroId, clienteId)
				.flatMap(giro -> aVista(giro, LocalDate.now(clock)));
	}

	@Transactional
	public Mono<AbonoResponse> abonar(String clienteId, String giroId, AbonoRequest request) {
		validarSolicitud(request);
		LocalDate hoy = LocalDate.now(clock);
		return giroDelCliente(giroId, clienteId)
				.flatMap(giro -> cuentaRepository.findByCuentaIdAndClienteId(request.cuentaDestino(), clienteId)
						.switchIfEmpty(Mono.error(ApiException.cuentaAjena()))
						.thenReturn(giro))
				.flatMap(giro -> {
					if (!remitenteMatcher.coincide(request.remitente(), giro.getRemitente())) {
						return Mono.error(ApiException.remitenteNoCoincide());
					}
					if (giro.getEstado() == EstadoGiro.ABONADO) {
						return Mono.error(ApiException.yaAbonado());
					}
					if (!disponibilidadAbono.sePuedeAbonar(giro.getEstado(), giro.getFechaValor(), hoy)) {
						return Mono.error(ApiException.noDisponible(motivoNoDisponible(giro, hoy)));
					}
					return tasaCatalogo.vigenteEn(giro.getFechaValor())
							.flatMap(tasa -> marcarAbonado(giro.getGiroId())
									.flatMap(actualizados -> {
										if (actualizados == 0) {
											return Mono.error(ApiException.yaAbonado());
										}
										long pesos = calculadoraPesos.aPesosEnteros(giro.getValorUsd(), tasa.getPesosPorDolar());
										String abonoId = "A-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
										String concepto = request.concepto().trim().toUpperCase(Locale.ROOT);
										giro.setEstado(EstadoGiro.ABONADO);
										return insertarAbono(abonoId, giro.getGiroId(), request.cuentaDestino(), concepto, pesos, hoy)
												.then(aVista(giro, hoy))
												.map(vista -> new AbonoResponse(
														abonoId,
														giro.getGiroId(),
														request.cuentaDestino(),
														concepto,
														pesos,
														hoy,
														vista));
									}));
				});
	}

	private Mono<Giro> giroDelCliente(String giroId, String clienteId) {
		return giroRepository.findById(giroId)
				.filter(giro -> clienteId.equals(giro.getClienteId()))
				.switchIfEmpty(Mono.error(ApiException.giroNoEncontrado()));
	}

	private Mono<Void> insertarAbono(
			String abonoId,
			String giroId,
			String cuentaDestino,
			String concepto,
			long valorCop,
			LocalDate fecha) {
		return databaseClient.sql("""
				INSERT INTO abono (abono_id, giro_id, cuenta_destino, concepto, valor_cop, fecha)
				VALUES (:abonoId, :giroId, :cuentaDestino, :concepto, :valorCop, :fecha)
				""")
				.bind("abonoId", abonoId)
				.bind("giroId", giroId)
				.bind("cuentaDestino", cuentaDestino)
				.bind("concepto", concepto)
				.bind("valorCop", valorCop)
				.bind("fecha", fecha)
				.then()
				.onErrorMap(ex -> {
					Throwable cause = ex;
					while (cause.getCause() != null && cause.getCause() != cause) {
						cause = cause.getCause();
					}
					String texto = String.valueOf(cause.getMessage()).toLowerCase();
					if (texto.contains("duplicate") || texto.contains("unique") || texto.contains("abono_giro_id")) {
						return ApiException.yaAbonado();
					}
					return ex;
				});
	}

	private Mono<Long> marcarAbonado(String giroId) {
		return databaseClient.sql("""
				UPDATE giro
				SET estado = 'ABONADO'
				WHERE giro_id = :giroId AND estado = 'RECIBIDO'
				""")
				.bind("giroId", giroId)
				.fetch()
				.rowsUpdated();
	}

	private Mono<GiroVista> aVista(Giro giro, LocalDate hoy) {
		Mono<Long> pesos = giro.getEstado() == EstadoGiro.ABONADO
				? abonoRepository.findByGiroId(giro.getGiroId())
						.map(Abono::getValorCop)
						.switchIfEmpty(calcularPesos(giro))
				: calcularPesos(giro);
		return pesos.map(valorCop -> new GiroVista(
				giro.getGiroId(),
				giro.getValorUsd(),
				giro.getPaisOrigen(),
				giro.getFechaMensaje(),
				giro.getFechaValor(),
				giro.getEstado(),
				disponibilidadAbono.sePuedeAbonar(giro.getEstado(), giro.getFechaValor(), hoy),
				disponibilidadAbono.ultimoDia(giro.getFechaValor()),
				valorCop));
	}

	private Mono<Long> calcularPesos(Giro giro) {
		return tasaCatalogo.vigenteEn(giro.getFechaValor())
				.map(tasa -> calculadoraPesos.aPesosEnteros(giro.getValorUsd(), tasa.getPesosPorDolar()));
	}

	Mono<TasaCompra> tasaVigente(java.time.LocalDate fechaValor) {
		return tasaCompraRepository.findFirstByFechaLessThanEqualOrderByFechaDesc(fechaValor)
				.switchIfEmpty(Mono.error(ApiException.tasaAusente()));
	}

	private void validarSolicitud(AbonoRequest request) {
		if (request == null) {
			throw ApiException.validacion("Debe enviar cuenta destino, remitente y concepto.");
		}
		if (request.cuentaDestino() == null || request.cuentaDestino().isBlank()) {
			throw ApiException.validacion("La cuenta destino es obligatoria.");
		}
		if (request.remitente() == null) {
			throw ApiException.validacion("El remitente es obligatorio.");
		}
		String remitente = request.remitente().trim();
		if (remitente.length() < 3 || remitente.length() > 100) {
			throw ApiException.validacion("El remitente debe tener entre 3 y 100 caracteres.");
		}
		if (request.concepto() == null || !CONCEPTOS.contains(request.concepto().trim().toUpperCase(Locale.ROOT))) {
			throw ApiException.validacion("El concepto debe ser REMESA_FAMILIAR, SERVICIOS o DONACION.");
		}
	}

	private String motivoNoDisponible(Giro giro, LocalDate hoy) {
		if (hoy.isBefore(giro.getFechaValor())) {
			return "Los fondos de este giro todavía no están disponibles.";
		}
		if (hoy.isAfter(disponibilidadAbono.ultimoDia(giro.getFechaValor()))) {
			return "El plazo de 60 días para abonar este giro ya venció.";
		}
		return "Este giro no se puede abonar hoy.";
	}
}
