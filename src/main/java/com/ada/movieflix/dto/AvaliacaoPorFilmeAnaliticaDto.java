package com.ada.movieflix.dto;

import java.math.BigDecimal;

public record AvaliacaoPorFilmeAnaliticaDto(
        String filme,
        Long avaliacoes,
        BigDecimal notaTotal,
        BigDecimal notaMedia) {
}
