package com.ada.movieflix.datalake;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ada.movieflix.entity.Avaliacao;
import com.ada.movieflix.entity.Filme;
import com.ada.movieflix.entity.Usuario;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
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

        EtlMovieflix.CsvResult<Usuario> resultado = etl.validarUsuarios(arquivo);

        assertEquals(1, resultado.valid().size());
        assertEquals(2, resultado.rejected());
        assertEquals("Ana", resultado.valid().get(0).getNome());
    }

    @Test
    void validarAvaliacoesAceitaNotaDecimalERejeitaRelacionamentosInvalidos() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        Filme filme = new Filme();
        filme.setId(1L);
        MockMultipartFile arquivo = csv(
                "ratings.csv",
                "id,filmeId,nota,usuarioId\n"
                        + "1,1,4.5,1\n"
                        + "2,99,4.0,1\n"
                        + "3,1,6.0,1\n");

        EtlMovieflix.CsvResult<Avaliacao> resultado =
                etl.validarAvaliacoes(arquivo, List.of(usuario), List.of(filme));

        assertEquals(1, resultado.valid().size());
        assertEquals(2, resultado.rejected());
        assertEquals(0, resultado.valid().get(0).getNota().compareTo(new BigDecimal("4.5")));
        assertTrue(resultado.valid().get(0).getFilme() == filme);
    }

    private static MockMultipartFile csv(String filename, String content) {
        return new MockMultipartFile(
                "arquivo",
                filename,
                "text/csv",
                content.getBytes(StandardCharsets.UTF_8));
    }
}
