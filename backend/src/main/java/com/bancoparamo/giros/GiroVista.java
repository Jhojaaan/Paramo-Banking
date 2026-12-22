package com.bancoparamo.giros;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GiroVista(
		String giroId,
		BigDecimal valorUsd,
		String paisOrigen,
		LocalDate fechaMensaje,
		LocalDate fechaValor,
		EstadoGiro estado,
		boolean sePuedeAbonar,
		LocalDate ultimoDiaAbono,
		long valorCop) {
}
