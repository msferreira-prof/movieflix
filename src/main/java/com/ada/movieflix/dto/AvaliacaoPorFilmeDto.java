package com.ada.movieflix.dto;

import java.math.BigDecimal;

public record AvaliacaoPorFilmeDto(
        String filme,
        Long avaliacoes,
        BigDecimal notaTotal,
        BigDecimal notaMedia) {
}
