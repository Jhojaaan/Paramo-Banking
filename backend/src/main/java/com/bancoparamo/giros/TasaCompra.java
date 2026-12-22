package com.bancoparamo.giros;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("tasa_compra")
public class TasaCompra {

	@Id
	@Column("fecha")
	private LocalDate fecha;
	@Column("pesos_por_dolar")
	private BigDecimal pesosPorDolar;

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public BigDecimal getPesosPorDolar() {
		return pesosPorDolar;
	}

	public void setPesosPorDolar(BigDecimal pesosPorDolar) {
		this.pesosPorDolar = pesosPorDolar;
	}
}
