package com.ada.movieflix.dto;

public record FilmePopularDto(
        Long filmeId,
        String titulo,
        String genero,
        Long quantidadeAvaliacoes) {
}
