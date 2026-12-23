package com.ada.movieflix.dto;

import java.math.BigDecimal;

public record GeneroMelhorAvaliacaoDto(
        String genero,
        BigDecimal notaMedia,
        Long quantidadeAvaliacoes) {
}
