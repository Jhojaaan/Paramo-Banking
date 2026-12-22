package com.bancoparamo.giros;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import reactor.core.publisher.Mono;

@Component
public class TasaCatalogo {

	private final TasaCompraRepository tasaCompraRepository;
	private volatile List<TasaCompra> tasas = List.of();

	public TasaCatalogo(TasaCompraRepository tasaCompraRepository) {
		this.tasaCompraRepository = tasaCompraRepository;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void cargar() {
		this.tasas = tasaCompraRepository.findAll()
				.collectList()
				.blockOptional()
				.orElse(List.of())
				.stream()
				.sorted(Comparator.comparing(TasaCompra::getFecha))
				.toList();
	}

	public Mono<TasaCompra> vigenteEn(LocalDate fechaValor) {
		TasaCompra encontrada = null;
		for (TasaCompra tasa : tasas) {
			if (!tasa.getFecha().isAfter(fechaValor)) {
				encontrada = tasa;
			} else {
				break;
			}
		}
		if (encontrada == null) {
			return Mono.error(ApiException.tasaAusente());
		}
		return Mono.just(encontrada);
	}
}
