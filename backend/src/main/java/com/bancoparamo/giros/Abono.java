package com.bancoparamo.giros;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("abono")
public class Abono {

	@Id
	@Column("abono_id")
	private String abonoId;
	@Column("giro_id")
	private String giroId;
	@Column("cuenta_destino")
	private String cuentaDestino;
	@Column("concepto")
	private String concepto;
	@Column("valor_cop")
	private long valorCop;
	@Column("fecha")
	private LocalDate fecha;

	public String getAbonoId() {
		return abonoId;
	}

	public void setAbonoId(String abonoId) {
		this.abonoId = abonoId;
	}

	public String getGiroId() {
		return giroId;
	}

	public void setGiroId(String giroId) {
		this.giroId = giroId;
	}

	public String getCuentaDestino() {
		return cuentaDestino;
	}

	public void setCuentaDestino(String cuentaDestino) {
		this.cuentaDestino = cuentaDestino;
	}

	public String getConcepto() {
		return concepto;
	}

	public void setConcepto(String concepto) {
		this.concepto = concepto;
	}

	public long getValorCop() {
		return valorCop;
	}

	public void setValorCop(long valorCop) {
		this.valorCop = valorCop;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}
}
