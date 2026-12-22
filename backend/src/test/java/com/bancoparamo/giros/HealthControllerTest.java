package com.bancoparamo.giros;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@WebFluxTest(HealthController.class)
@AutoConfigureWebTestClient
class HealthControllerTest {

	@Autowired
	private WebTestClient webTestClient;

	@Test
	void healthReturnsUp() {
		webTestClient.get()
				.uri("/api/v1/health")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.status").isEqualTo("UP");
	}
}
