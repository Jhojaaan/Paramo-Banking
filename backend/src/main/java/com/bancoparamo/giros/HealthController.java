package com.bancoparamo.giros;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

/**
 * Comprobación de conectividad. No bloquea el event loop.
 * Los endpoints de negocio (giros / abono) no forman parte de este scaffold.
 */
@RestController
@RequestMapping("/api/v1")
public class HealthController {

	@GetMapping("/health")
	public Mono<Map<String, String>> health() {
		return Mono.just(Map.of("status", "UP"));
	}
}
