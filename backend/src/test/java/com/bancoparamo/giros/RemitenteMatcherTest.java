package com.bancoparamo.giros;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RemitenteMatcherTest {

	private final RemitenteMatcher matcher = new RemitenteMatcher();

	@Test
	void aceptaTildesYEnie() {
		assertTrue(matcher.coincide("José Ignacio Muñoz Peña", "JOSE IGNACIO MUNOZ PENA"));
	}

	@Test
	void aceptaPrefijoCuandoElRegistroEstaCortadoA35() {
		assertTrue(matcher.coincide(
				"María Fernanda de los Ángeles Castañeda",
				"MARIA FERNANDA DE LOS ANGELES CASTA"));
	}

	@Test
	void rechazaUnNombreDistinto() {
		assertFalse(matcher.coincide("Pedro Nunez Diaz", "JOSE IGNACIO MUNOZ PENA"));
	}
}
