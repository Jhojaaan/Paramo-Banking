package com.bancoparamo.giros;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class CargaDatosIniciales implements ApplicationRunner {

	private final DatabaseClient databaseClient;

	public CargaDatosIniciales(DatabaseClient databaseClient) {
		this.databaseClient = databaseClient;
	}

	@Override
	public void run(ApplicationArguments args) {
		inicializar().block();
	}

	public Mono<Void> inicializar() {
		return ejecutar("schema.sql").then(ejecutar("data.sql"));
	}

	public Mono<Void> restaurarMuestra() {
		return databaseClient.sql("DELETE FROM abono").then()
				.then(databaseClient.sql("DELETE FROM giro WHERE giro_id LIKE 'G-P-%'").then())
				.then(databaseClient.sql("""
						UPDATE giro SET estado = 'RECIBIDO'
						WHERE giro_id IN ('G-301','G-302','G-303','G-304','G-305','G-307')
						""").then())
				.then(databaseClient.sql("UPDATE giro SET estado = 'ABONADO' WHERE giro_id = 'G-306'").then())
				.then(ejecutar("data.sql"));
	}

	private Mono<Void> ejecutar(String classpath) {
		return Mono.fromCallable(() -> leer(classpath))
				.flatMapMany(this::sentencias)
				.concatMap(sql -> databaseClient.sql(sql).then())
				.then();
	}

	private Flux<String> sentencias(String script) {
		return Flux.fromArray(script.split(";"))
				.map(String::trim)
				.filter(sql -> !sql.isEmpty());
	}

	private String leer(String classpath) throws IOException {
		return new ClassPathResource(classpath).getContentAsString(StandardCharsets.UTF_8);
	}
}
