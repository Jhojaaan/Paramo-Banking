package com.bancoparamo.giros;

import java.util.List;

public record PaginaGiros(int page, int size, long total, List<GiroVista> items) {
}
