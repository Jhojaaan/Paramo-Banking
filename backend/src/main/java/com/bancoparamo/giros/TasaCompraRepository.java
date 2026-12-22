package com.bancoparamo.giros;

import java.time.LocalDate;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;

public interface TasaCompraRepository extends ReactiveCrudRepository<TasaCompra, LocalDate> {

	Mono<TasaCompra> findFirstByFechaLessThanEqualOrderByFechaDesc(LocalDate fechaValor);
}
