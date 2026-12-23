package com.ada.movieflix.datalake;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.ada.movieflix.entity.Usuario;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class EtlMovieflixTest {

    private final EtlMovieflix etl = new EtlMovieflix();

    @Test
    void validarUsuariosAceitaLinhasValidasERejeitaLinhasInvalidas() throws Exception {
        MockMultipartFile arquivo = csv(
                "usuarios.csv",
                "id,nome,idade,pais\n"
                        + "1,Ana,24,Brasil\n"
                        + "2,Bia,151,Brasil\n"
                        + "1,Caio,32,Portugal\n");

        EtlMovieflix.CsvResult<EtlMovieflix.UsuarioImportacao> resultado =
                etl.validarUsuarios(arquivo);

        assertEquals(1, resultado.valid().size());
        assertEquals(2, resultado.rejected());
        assertEquals(1L, resultado.valid().get(0).idOrigem());
        assertEquals("Ana", resultado.valid().get(0).usuario().getNome());
        assertNull(resultado.valid().get(0).usuario().getId());
    }

    @Test
    void validarAvaliacoesAceitaNotaDecimalERejeitaRelacionamentosInvalidos() throws Exception {
        MockMultipartFile arquivo = csv(
                "ratings.csv",
                "id,filmeId,nota,usuarioId,data\n"
                        + "1,1,4.5,1,2024-01-01\n"
                        + "2,99,4.0,1,2024-01-02\n"
                        + "3,1,6.0,1,2024-01-03\n"
                        + "4,1,4.0,1,not-a-date\n");

        EtlMovieflix.CsvResult<EtlMovieflix.AvaliacaoImportacao> resultado =
                etl.validarAvaliacoes(arquivo, Set.of(1L), Set.of(1L));

        assertEquals(1, resultado.valid().size());
        assertEquals(3, resultado.rejected());
        assertEquals(1L, resultado.valid().get(0).idOrigem());
        assertEquals(1L, resultado.valid().get(0).filmeIdOrigem());
        assertEquals(1L, resultado.valid().get(0).usuarioIdOrigem());
        assertEquals(0, resultado.valid().get(0).nota().compareTo(new BigDecimal("4.5")));
        assertEquals(LocalDate.parse("2024-01-01"), resultado.valid().get(0).data());
    }

    private static MockMultipartFile csv(String filename, String content) {
        return new MockMultipartFile(
                "arquivo",
                filename,
                "text/csv",
                content.getBytes(StandardCharsets.UTF_8));
    }
}
