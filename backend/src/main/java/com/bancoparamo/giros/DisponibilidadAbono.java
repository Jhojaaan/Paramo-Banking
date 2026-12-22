package com.bancoparamo.giros;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

@Component
public class DisponibilidadAbono {

	public static final int DIAS_PLAZO = 60;

	public LocalDate ultimoDia(LocalDate fechaValor) {
		return fechaValor.plusDays(DIAS_PLAZO);
	}

	public boolean sePuedeAbonar(EstadoGiro estado, LocalDate fechaValor, LocalDate hoy) {
		if (estado != EstadoGiro.RECIBIDO) {
			return false;
		}
		if (hoy.isBefore(fechaValor)) {
			return false;
		}
		return !hoy.isAfter(ultimoDia(fechaValor));
	}
}
