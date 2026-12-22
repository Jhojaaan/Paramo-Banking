package com.bancoparamo.giros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest
@AutoConfigureWebTestClient
class GirosApiTest {

	@Autowired
	private WebTestClient webTestClient;
	@Autowired
	private Clock clock;
	@Autowired
	private GiroService giroService;
	@Autowired
	private CargaDatosIniciales cargaDatosIniciales;

	@BeforeEach
	void restaurar() {
		cargaDatosIniciales.restaurarMuestra().block();
	}

	@Test
	void relojPorDefectoEs22Diciembre2026EnBogota() {
		assertEquals(ZoneId.of("America/Bogota"), clock.getZone());
		assertEquals(LocalDate.of(2026, 12, 22), LocalDate.now(clock));
	}

	@Test
	void g301UsaLaTasaDel7DeDiciembre() {
		var tasa = giroService.tasaVigente(LocalDate.of(2026, 12, 8)).block();
		assertEquals(LocalDate.of(2026, 12, 7), tasa.getFecha());
		assertEquals(0, tasa.getPesosPorDolar().compareTo(new java.math.BigDecimal("3874.15")));
	}

	@Test
	void listaSoloLosGirosDelClienteAutenticadoSinRemitente() {
		webTestClient.get()
				.uri("/api/v1/giros?page=0&size=10")
				.header("X-Cliente-Id", "CL-01")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.total").isEqualTo(6)
				.jsonPath("$.items[0].giroId").isEqualTo("G-303")
				.jsonPath("$.items[0].sePuedeAbonar").isEqualTo(false)
				.jsonPath("$.items[*].remitente").doesNotExist()
				.jsonPath("$.items[?(@.giroId=='G-306')].valorCop").isEqualTo(2482532)
				.jsonPath("$.items[?(@.giroId=='G-304')].sePuedeAbonar").isEqualTo(true)
				.jsonPath("$.items[?(@.giroId=='G-305')].sePuedeAbonar").isEqualTo(false);

		webTestClient.get()
				.uri("/api/v1/giros")
				.header("X-Cliente-Id", "CL-02")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.total").isEqualTo(1)
				.jsonPath("$.items[0].giroId").isEqualTo("G-307");
	}

	@Test
	void paginaDeADosMasRecientesPrimero() {
		webTestClient.get()
				.uri("/api/v1/giros?page=0&size=2")
				.header("X-Cliente-Id", "CL-01")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.items.length()").isEqualTo(2)
				.jsonPath("$.items[0].giroId").isEqualTo("G-303")
				.jsonPath("$.items[1].giroId").isEqualTo("G-302");
	}

	@Test
	void sinEncabezadoDevuelve401() {
		webTestClient.get()
				.uri("/api/v1/giros")
				.exchange()
				.expectStatus().isUnauthorized()
				.expectBody()
				.jsonPath("$.codigo").isEqualTo("NO_AUTENTICADO");
	}

	@Test
	void giroAjenoOInexistenteDevuelve404() {
		webTestClient.post()
				.uri("/api/v1/giros/G-307/abono")
				.header("X-Cliente-Id", "CL-01")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(Map.of(
						"cuentaDestino", "AH-1001",
						"remitente", "Chiara Rossi",
						"concepto", "REMESA_FAMILIAR"))
				.exchange()
				.expectStatus().isNotFound()
				.expectBody()
				.jsonPath("$.codigo").isEqualTo("GIRO_NO_ENCONTRADO")
				.jsonPath("$.mensaje").value(msg -> assertFalse(msg.toString().toUpperCase().contains("CHIARA")));

		webTestClient.post()
				.uri("/api/v1/giros/G-999/abono")
				.header("X-Cliente-Id", "CL-01")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(Map.of(
						"cuentaDestino", "AH-1001",
						"remitente", "Jose Ignacio Munoz Pena",
						"concepto", "REMESA_FAMILIAR"))
				.exchange()
				.expectStatus().isNotFound();
	}

	@Test
	void cuentaAjenaEsRechazada() {
		webTestClient.post()
				.uri("/api/v1/giros/G-301/abono")
				.header("X-Cliente-Id", "CL-01")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(Map.of(
						"cuentaDestino", "AH-2001",
						"remitente", "José Ignacio Muñoz Peña",
						"concepto", "REMESA_FAMILIAR"))
				.exchange()
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.codigo").isEqualTo("CUENTA_NO_PERMITIDA");
	}

	@Test
	void remitenteIncorrectoNoRevelaElNombreGuardado() {
		webTestClient.post()
				.uri("/api/v1/giros/G-301/abono")
				.header("X-Cliente-Id", "CL-01")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(Map.of(
						"cuentaDestino", "AH-1001",
						"remitente", "Pedro Nunez Diaz",
						"concepto", "REMESA_FAMILIAR"))
				.exchange()
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.codigo").isEqualTo("REMITENTE_NO_COINCIDE")
				.jsonPath("$.mensaje").value(msg -> {
					String texto = msg.toString().toUpperCase();
					assertFalse(texto.contains("JOSE"));
					assertFalse(texto.contains("MUNOZ"));
				});
	}

	@Test
	void remitenteFueraDeLongitudEsValidacion() {
		webTestClient.post()
				.uri("/api/v1/giros/G-301/abono")
				.header("X-Cliente-Id", "CL-01")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(Map.of(
						"cuentaDestino", "AH-1001",
						"remitente", "AB",
						"concepto", "REMESA_FAMILIAR"))
				.exchange()
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.codigo").isEqualTo("VALIDACION");
	}

	@Test
	void abonoConTildesYPrefijoDe35Caracteres() {
		webTestClient.post()
				.uri("/api/v1/giros/G-302/abono")
				.header("X-Cliente-Id", "CL-01")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(Map.of(
						"cuentaDestino", "CC-1002",
						"remitente", "María Fernanda de los Ángeles Castañeda",
						"concepto", "SERVICIOS"))
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.giro.estado").isEqualTo("ABONADO")
				.jsonPath("$.giro.remitente").doesNotExist()
				.jsonPath("$.valorCop").isNumber();
	}

	@Test
	void g304SePuedeAbonarElDia60() {
		webTestClient.post()
				.uri("/api/v1/giros/G-304/abono")
				.header("X-Cliente-Id", "CL-01")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(Map.of(
						"cuentaDestino", "AH-1001",
						"remitente", "Lucía Ibáñez Rojas",
						"concepto", "REMESA_FAMILIAR"))
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.giro.estado").isEqualTo("ABONADO");
	}

	@Test
	void g303NoSePuedeAbonarHoy() {
		webTestClient.post()
				.uri("/api/v1/giros/G-303/abono")
				.header("X-Cliente-Id", "CL-01")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(Map.of(
						"cuentaDestino", "AH-1001",
						"remitente", "Andrés Gómez Lara",
						"concepto", "DONACION"))
				.exchange()
				.expectStatus().value(status -> assertEquals(422, status))
				.expectBody()
				.jsonPath("$.codigo").isEqualTo("GIRO_NO_DISPONIBLE");
	}

	@Test
	void dosAbonosSimultaneosSoloUnoGana() throws Exception {
		var executor = Executors.newFixedThreadPool(2);
		var start = new CountDownLatch(1);
		var body = Map.of(
				"cuentaDestino", "AH-1001",
				"remitente", "Jose Ignacio Munoz Pena",
				"concepto", "REMESA_FAMILIAR");
		Future<Integer> first = executor.submit(() -> abonarCuando(start, body));
		Future<Integer> second = executor.submit(() -> abonarCuando(start, body));
		start.countDown();
		int a = first.get(20, TimeUnit.SECONDS);
		int b = second.get(20, TimeUnit.SECONDS);
		executor.shutdownNow();
		assertEquals(1, List.of(a, b).stream().filter(status -> status == 201).count());
		assertEquals(1, List.of(a, b).stream().filter(status -> status == 409).count());
		webTestClient.get()
				.uri("/api/v1/giros")
				.header("X-Cliente-Id", "CL-01")
				.exchange()
				.expectBody()
				.jsonPath("$.items[?(@.giroId=='G-301')].estado").isEqualTo("ABONADO");
	}

	private int abonarCuando(CountDownLatch start, Map<String, String> body) throws InterruptedException {
		start.await(5, TimeUnit.SECONDS);
		return webTestClient.post()
				.uri("/api/v1/giros/G-301/abono")
				.header("X-Cliente-Id", "CL-01")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(body)
				.exchange()
				.returnResult(String.class)
				.getStatus()
				.value();
	}
}
