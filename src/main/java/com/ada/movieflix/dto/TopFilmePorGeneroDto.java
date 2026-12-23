package com.ada.movieflix.dto;

import java.math.BigDecimal;

public record TopFilmePorGeneroDto(
        String genero,
        Long filmeId,
        String titulo,
        BigDecimal notaMedia,
        Long quantidadeAvaliacoes,
        Integer posicao) {
}
