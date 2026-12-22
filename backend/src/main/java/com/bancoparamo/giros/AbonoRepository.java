package com.bancoparamo.giros;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;

public interface AbonoRepository extends ReactiveCrudRepository<Abono, String> {

	Mono<Abono> findByGiroId(String giroId);
}
