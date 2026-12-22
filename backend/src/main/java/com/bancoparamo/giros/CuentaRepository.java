package com.bancoparamo.giros;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;

public interface CuentaRepository extends ReactiveCrudRepository<Cuenta, String> {

	Mono<Cuenta> findByCuentaIdAndClienteId(String cuentaId, String clienteId);
}
