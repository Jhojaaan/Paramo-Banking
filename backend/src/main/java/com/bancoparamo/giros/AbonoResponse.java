package com.bancoparamo.giros;

import java.time.LocalDate;

public record AbonoResponse(
		String abonoId,
		String giroId,
		String cuentaDestino,
		String concepto,
		long valorCop,
		LocalDate fecha,
		GiroVista giro) {
}
