package com.ada.movieflix.controller;

import com.ada.movieflix.datalake.EtlMovieflix;
import com.ada.movieflix.entity.Avaliacao;
import com.ada.movieflix.entity.Filme;
import com.ada.movieflix.entity.Usuario;
import com.ada.movieflix.repository.AvaliacaoRepository;
import com.ada.movieflix.repository.FilmeRepository;
import com.ada.movieflix.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/importacao")
public class ImportacaoController {

    private final EtlMovieflix etl;
    private final UsuarioRepository usuarioRepository;
    private final FilmeRepository filmeRepository;
    private final AvaliacaoRepository avaliacaoRepository;

    public ImportacaoController(
            EtlMovieflix etl,
            UsuarioRepository usuarioRepository,
            FilmeRepository filmeRepository,
            AvaliacaoRepository avaliacaoRepository) {
        this.etl = etl;
        this.usuarioRepository = usuarioRepository;
        this.filmeRepository = filmeRepository;
        this.avaliacaoRepository = avaliacaoRepository;
    }

    @PostMapping(
        value = "/arquivos",
        consumes = "multipart/form-data"
    )
    @Transactional
    public ResponseEntity<Map<String, Integer>> importar(
        @RequestParam("usuarios") MultipartFile usuarios,
        @RequestParam("filmes") MultipartFile filmes,
        @RequestParam("avaliacoes") MultipartFile avaliacoes
    ) throws IOException {

        EtlMovieflix.CsvResult<Usuario> usuariosValidados = etl.validarUsuarios(usuarios);
        EtlMovieflix.CsvResult<Filme> filmesValidados = etl.validarFilmes(filmes);
        EtlMovieflix.CsvResult<Avaliacao> avaliacoesValidadas =
            etl.validarAvaliacoes(
                avaliacoes,
                usuariosValidados.valid(),
                filmesValidados.valid());

        List<Usuario> usuariosSalvos =
            usuarioRepository.saveAll(usuariosValidados.valid());
        List<Filme> filmesSalvos =
            filmeRepository.saveAll(filmesValidados.valid());

        Map<Long, Usuario> usuariosPorId = usuariosSalvos.stream()
            .collect(Collectors.toMap(Usuario::getId, Function.identity()));
        Map<Long, Filme> filmesPorId = filmesSalvos.stream()
            .collect(Collectors.toMap(Filme::getId, Function.identity()));

        for (Avaliacao avaliacao : avaliacoesValidadas.valid()) {
            avaliacao.setUsuario(usuariosPorId.get(avaliacao.getUsuario().getId()));
            avaliacao.setFilme(filmesPorId.get(avaliacao.getFilme().getId()));
        }
        avaliacaoRepository.saveAll(avaliacoesValidadas.valid());

        Map<String, Integer> resultado = Map.of(
            "usuarios", usuariosValidados.valid().size(),
            "filmes", filmesValidados.valid().size(),
            "avaliacoes", avaliacoesValidadas.valid().size(),
            "usuariosRejeitados", usuariosValidados.rejected(),
            "filmesRejeitados", filmesValidados.rejected(),
            "avaliacoesRejeitadas", avaliacoesValidadas.rejected());

        return ResponseEntity.ok(resultado);
    }
}