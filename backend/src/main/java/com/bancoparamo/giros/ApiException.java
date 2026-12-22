package com.bancoparamo.giros;

import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {

	private final HttpStatus status;
	private final String codigo;

	public ApiException(HttpStatus status, String codigo, String mensaje) {
		super(mensaje);
		this.status = status;
		this.codigo = codigo;
	}

	public HttpStatus getStatus() {
		return status;
	}

	public String getCodigo() {
		return codigo;
	}

	public static ApiException noAutenticado() {
		return new ApiException(HttpStatus.UNAUTHORIZED, "NO_AUTENTICADO",
				"Debe indicar un cliente válido en el encabezado X-Cliente-Id.");
	}

	public static ApiException giroNoEncontrado() {
		return new ApiException(HttpStatus.NOT_FOUND, "GIRO_NO_ENCONTRADO",
				"No se encontró el giro solicitado.");
	}

	public static ApiException validacion(String mensaje) {
		return new ApiException(HttpStatus.BAD_REQUEST, "VALIDACION", mensaje);
	}

	public static ApiException cuentaAjena() {
		return new ApiException(HttpStatus.BAD_REQUEST, "CUENTA_NO_PERMITIDA",
				"La cuenta destino no pertenece al cliente autenticado.");
	}

	public static ApiException remitenteNoCoincide() {
		return new ApiException(HttpStatus.BAD_REQUEST, "REMITENTE_NO_COINCIDE",
				"El nombre escrito no coincide con el del giro.");
	}

	public static ApiException noDisponible(String mensaje) {
		return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "GIRO_NO_DISPONIBLE", mensaje);
	}

	public static ApiException yaAbonado() {
		return new ApiException(HttpStatus.CONFLICT, "GIRO_YA_ABONADO",
				"Este giro ya fue abonado.");
	}

	public static ApiException tasaAusente() {
		return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "TASA_NO_DISPONIBLE",
				"No hay tasa de compra publicada para la fecha valor del giro.");
	}
}
