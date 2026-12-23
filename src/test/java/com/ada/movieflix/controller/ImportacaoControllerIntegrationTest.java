package com.ada.movieflix.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.ada.movieflix.entity.FatoAvaliacao;
import com.ada.movieflix.repository.FatoAvaliacaoRepository;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
class ImportacaoControllerIntegrationTest {

    @Autowired
    private ImportacaoController controller;

    @Autowired
    private FatoAvaliacaoRepository fatoAvaliacaoRepository;

    @Test
    @Transactional
    void importarPersisteFatoComIdGeradoEDadosDaAvaliacao() throws Exception {
        String identificador = UUID.randomUUID().toString();
        String nomeUsuario = "Usuário " + identificador;
        String tituloFilme = "Filme " + identificador;

        ResponseEntity<java.util.Map<String, Integer>> resposta = controller.importar(
                csv("usuarios.csv", "id,nome,idade,pais\n101," + nomeUsuario + ",30,Brasil\n"),
                csv("filmes.csv", "id,titulo,genero,ano\n202," + tituloFilme + ",Drama,2024\n"),
                csv("ratings.csv",
                        "id,filmeId,nota,usuarioId,data\n"
                                + "303,202,4.5,101,2024-01-01\n"));

        assertEquals(200, resposta.getStatusCode().value());
        assertEquals(1, resposta.getBody().get("fatos"));

        FatoAvaliacao fato = fatoAvaliacaoRepository.findAll().stream()
                .filter(registro -> nomeUsuario.equals(registro.getUsuario())
                        && tituloFilme.equals(registro.getFilme()))
                .findFirst()
                .orElseThrow();

        assertNotNull(fato.getIdAvaliacao());
        assertEquals("4.5", fato.getNota().toPlainString());
        assertEquals("2024-01-01", fato.getData().toString());
    }

    private static MockMultipartFile csv(String filename, String content) {
        return new MockMultipartFile(
                filename,
                filename,
                "text/csv",
                content.getBytes(StandardCharsets.UTF_8));
    }
}
