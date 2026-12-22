package com.bancoparamo.giros;

import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface GiroRepository extends ReactiveCrudRepository<Giro, String> {

	Flux<Giro> findByClienteIdOrderByFechaMensajeDescGiroIdDesc(String clienteId, Pageable pageable);

	Mono<Long> countByClienteId(String clienteId);
}
