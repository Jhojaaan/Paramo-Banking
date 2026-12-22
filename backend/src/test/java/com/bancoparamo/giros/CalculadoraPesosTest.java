package com.bancoparamo.giros;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class CalculadoraPesosTest {

	private final CalculadoraPesos calculadora = new CalculadoraPesos();

	@Test
	void g306Da2482532ConHalfUp() {
		long pesos = calculadora.aPesosEnteros(new BigDecimal("650.00"), new BigDecimal("3861.70"));
		assertEquals(2_482_532L, pesos);
	}

	@Test
	void comisionConIvaEs714() {
		assertEquals(new BigDecimal("7.1400"), calculadora.comisionConIva());
	}
}
