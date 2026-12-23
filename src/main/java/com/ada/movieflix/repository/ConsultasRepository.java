package com.ada.movieflix.repository;

import com.ada.movieflix.dto.AvaliacaoPorFilmeAnaliticaDto;
import com.ada.movieflix.dto.AvaliacaoPorFilmeDto;
import com.ada.movieflix.dto.AvaliacaoPorPaisDto;
import com.ada.movieflix.dto.NotaMediaPorFaixaEtariaDto;
import com.ada.movieflix.dto.TopFilmePorGeneroDto;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ConsultasRepository {

    private final JdbcTemplate jdbcTemplate;

    public ConsultasRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<AvaliacaoPorFilmeDto> buscarAvaliacoesPorFilme() {
        return jdbcTemplate.query("""
                SELECT filme, avaliacoes, nota_total, nota_media
                FROM mart_avaliacoes_por_filme
                ORDER BY filme
                """,
                (resultSet, rowNumber) -> new AvaliacaoPorFilmeDto(
                        resultSet.getString("filme"),
                        resultSet.getLong("avaliacoes"),
                        resultSet.getBigDecimal("nota_total"),
                        resultSet.getBigDecimal("nota_media")));
    }

    public List<TopFilmePorGeneroDto> buscarTop10FilmesPorGenero() {
        return jdbcTemplate.query("""
                SELECT genero, filme_id, titulo, nota_media,
                       quantidade_avaliacoes, posicao
                FROM mart_top_10_filmes_por_genero
                ORDER BY genero, posicao
                """,
                (resultSet, rowNumber) -> new TopFilmePorGeneroDto(
                        resultSet.getString("genero"),
                        resultSet.getLong("filme_id"),
                        resultSet.getString("titulo"),
                        resultSet.getBigDecimal("nota_media"),
                        resultSet.getLong("quantidade_avaliacoes"),
                        resultSet.getInt("posicao")));
    }

    public List<NotaMediaPorFaixaEtariaDto> buscarNotaMediaPorFaixaEtaria() {
        return jdbcTemplate.query("""
                SELECT faixa_etaria, nota_media, quantidade_avaliacoes
                FROM mart_nota_media_por_faixa_etaria
                ORDER BY CASE faixa_etaria
                    WHEN '0-17' THEN 1
                    WHEN '18-25' THEN 2
                    WHEN '26-35' THEN 3
                    WHEN '36-50' THEN 4
                    WHEN '51+' THEN 5
                    ELSE 6
                END
                """,
                (resultSet, rowNumber) -> new NotaMediaPorFaixaEtariaDto(
                        resultSet.getString("faixa_etaria"),
                        resultSet.getBigDecimal("nota_media"),
                        resultSet.getLong("quantidade_avaliacoes")));
    }

    public List<AvaliacaoPorPaisDto> buscarAvaliacoesPorPais() {
        return jdbcTemplate.query("""
                SELECT pais, quantidade_avaliacoes
                FROM mart_avaliacoes_por_pais
                ORDER BY pais
                """,
                (resultSet, rowNumber) -> new AvaliacaoPorPaisDto(
                        resultSet.getString("pais"),
                        resultSet.getLong("quantidade_avaliacoes")));
    }

    public List<AvaliacaoPorFilmeAnaliticaDto> buscarConsultaAnaliticaAvaliacoesPorFilme() {
        return jdbcTemplate.query("""
                SELECT *
                FROM mart_avaliacoes_por_filme
                ORDER BY nota_total DESC
                """,
                (resultSet, rowNumber) -> new AvaliacaoPorFilmeAnaliticaDto(
                        resultSet.getString("filme"),
                        resultSet.getLong("avaliacoes"),
                        resultSet.getBigDecimal("nota_total"),
                        resultSet.getBigDecimal("nota_media")));
    }
}
