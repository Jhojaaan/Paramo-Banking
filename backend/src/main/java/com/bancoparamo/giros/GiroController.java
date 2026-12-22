package com.bancoparamo.giros;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1")
public class GiroController {

	private final GiroService giroService;
	private final ClienteAutenticado clienteAutenticado;

	public GiroController(GiroService giroService, ClienteAutenticado clienteAutenticado) {
		this.giroService = giroService;
		this.clienteAutenticado = clienteAutenticado;
	}

	@GetMapping("/giros")
	public Mono<PaginaGiros> listar(
			@RequestHeader(value = "X-Cliente-Id", required = false) String clienteId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		String cliente = clienteAutenticado.exigir(clienteId);
		return giroService.listar(cliente, page, size);
	}

	@PostMapping("/giros/{giroId}/abono")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<AbonoResponse> abonar(
			@RequestHeader(value = "X-Cliente-Id", required = false) String clienteId,
			@PathVariable String giroId,
			@RequestBody AbonoRequest request) {
		String cliente = clienteAutenticado.exigir(clienteId);
		return giroService.abonar(cliente, giroId, request);
	}
}
