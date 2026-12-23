package com.ada.movieflix.dto;

import java.math.BigDecimal;

public record NotaMediaPorFaixaEtariaDto(
        String faixaEtaria,
        BigDecimal notaMedia,
        Long quantidadeAvaliacoes) {
}
