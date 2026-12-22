package com.bancoparamo.giros;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class DisponibilidadAbonoTest {

	private final DisponibilidadAbono disponibilidad = new DisponibilidadAbono();
	private final LocalDate hoy = LocalDate.of(2026, 12, 22);

	@Test
	void g303NoSePuedeAbonarPorqueLaFechaValorEsFutura() {
		assertFalse(disponibilidad.sePuedeAbonar(
				EstadoGiro.RECIBIDO, LocalDate.of(2026, 12, 23), hoy));
	}

	@Test
	void g305NoSePuedeAbonarPorqueElPlazoVencio() {
		assertFalse(disponibilidad.sePuedeAbonar(
				EstadoGiro.RECIBIDO, LocalDate.of(2026, 10, 15), hoy));
	}

	@Test
	void g304SePuedeAbonarElDia60Inclusive() {
		assertTrue(disponibilidad.sePuedeAbonar(
				EstadoGiro.RECIBIDO, LocalDate.of(2026, 10, 23), hoy));
	}

	@Test
	void g306AbonadoNoSePuedeVolverAAbonar() {
		assertFalse(disponibilidad.sePuedeAbonar(
				EstadoGiro.ABONADO, LocalDate.of(2026, 12, 9), hoy));
	}
}
