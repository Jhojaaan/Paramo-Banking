package com.bancoparamo.giros;

import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class ClienteAutenticado {

	private static final Set<String> CLIENTES = Set.of("CL-01", "CL-02");

	public String exigir(String clienteId) {
		if (clienteId == null || clienteId.isBlank() || !CLIENTES.contains(clienteId.trim())) {
			throw ApiException.noAutenticado();
		}
		return clienteId.trim();
	}
}
