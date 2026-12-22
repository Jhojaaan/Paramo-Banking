package com.bancoparamo.giros;

import java.text.Normalizer;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component
public class RemitenteMatcher {

	public boolean coincide(String escrito, String registrado) {
		if (escrito == null || registrado == null) {
			return false;
		}
		String escritoNorm = normalizar(escrito);
		String registradoNorm = normalizar(registrado);
		if (registrado.length() == 35) {
			return escritoNorm.startsWith(registradoNorm);
		}
		return escritoNorm.equals(registradoNorm);
	}

	String normalizar(String valor) {
		String sinTildes = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
				.replaceAll("\\p{M}+", "");
		return sinTildes
				.replace('ñ', 'n')
				.replace('Ñ', 'N')
				.toUpperCase(Locale.ROOT)
				.replaceAll("\\s+", " ");
	}
}
