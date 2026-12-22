package com.bancoparamo.giros;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("giro")
public class Giro {

	@Id
	@Column("giro_id")
	private String giroId;
	@Column("cliente_id")
	private String clienteId;
	@Column("valor_usd")
	private BigDecimal valorUsd;
	@Column("pais_origen")
	private String paisOrigen;
	@Column("remitente")
	private String remitente;
	@Column("fecha_mensaje")
	private LocalDate fechaMensaje;
	@Column("fecha_valor")
	private LocalDate fechaValor;
	@Column("estado")
	private EstadoGiro estado;

	public String getGiroId() {
		return giroId;
	}

	public void setGiroId(String giroId) {
		this.giroId = giroId;
	}

	public String getClienteId() {
		return clienteId;
	}

	public void setClienteId(String clienteId) {
		this.clienteId = clienteId;
	}

	public BigDecimal getValorUsd() {
		return valorUsd;
	}

	public void setValorUsd(BigDecimal valorUsd) {
		this.valorUsd = valorUsd;
	}

	public String getPaisOrigen() {
		return paisOrigen;
	}

	public void setPaisOrigen(String paisOrigen) {
		this.paisOrigen = paisOrigen;
	}

	public String getRemitente() {
		return remitente;
	}

	public void setRemitente(String remitente) {
		this.remitente = remitente;
	}

	public LocalDate getFechaMensaje() {
		return fechaMensaje;
	}

	public void setFechaMensaje(LocalDate fechaMensaje) {
		this.fechaMensaje = fechaMensaje;
	}

	public LocalDate getFechaValor() {
		return fechaValor;
	}

	public void setFechaValor(LocalDate fechaValor) {
		this.fechaValor = fechaValor;
	}

	public EstadoGiro getEstado() {
		return estado;
	}

	public void setEstado(EstadoGiro estado) {
		this.estado = estado;
	}
}
