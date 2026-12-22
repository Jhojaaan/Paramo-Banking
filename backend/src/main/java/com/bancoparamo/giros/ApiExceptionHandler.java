package com.bancoparamo.giros;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebInputException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ApiError> handleApi(ApiException ex) {
		return ResponseEntity.status(ex.getStatus())
				.body(new ApiError(ex.getCodigo(), sanitizar(ex.getMessage())));
	}

	@ExceptionHandler(ServerWebInputException.class)
	public ResponseEntity<ApiError> handleInput(ServerWebInputException ex) {
		return ResponseEntity.badRequest()
				.body(new ApiError("VALIDACION", "La solicitud no tiene el formato esperado."));
	}

	private String sanitizar(String mensaje) {
		if (mensaje == null) {
			return "No se pudo completar la operación.";
		}
		return mensaje;
	}
}
