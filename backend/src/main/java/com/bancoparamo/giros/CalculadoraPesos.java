package com.bancoparamo.giros;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

@Component
public class CalculadoraPesos {

	static final BigDecimal COMISION_USD = new BigDecimal("6.00");
	static final BigDecimal IVA = new BigDecimal("0.19");

	public BigDecimal comisionConIva() {
		return COMISION_USD.add(COMISION_USD.multiply(IVA));
	}

	public long aPesosEnteros(BigDecimal valorUsd, BigDecimal tasaCompra) {
		BigDecimal netoUsd = valorUsd.subtract(comisionConIva());
		return netoUsd.multiply(tasaCompra)
				.setScale(0, RoundingMode.HALF_UP)
				.longValueExact();
	}
}
