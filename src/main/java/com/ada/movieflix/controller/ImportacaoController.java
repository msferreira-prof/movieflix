package com.ada.movieflix.controller;

import com.ada.movieflix.datalake.EtlMovieflix;
import com.ada.movieflix.entity.Avaliacao;
import com.ada.movieflix.entity.FatoAvaliacao;
import com.ada.movieflix.entity.Filme;
import com.ada.movieflix.entity.Usuario;
import com.ada.movieflix.repository.AvaliacaoRepository;
import com.ada.movieflix.repository.FatoAvaliacaoRepository;
import com.ada.movieflix.repository.FilmeRepository;
import com.ada.movieflix.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/importacao")
@Tag(name = "Importação", description = "Importação de usuários, filmes e avaliações via CSV.")
public class ImportacaoController {

    private final EtlMovieflix etl;
    private final UsuarioRepository usuarioRepository;
    private final FilmeRepository filmeRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final FatoAvaliacaoRepository fatoAvaliacaoRepository;

    public ImportacaoController(
            EtlMovieflix etl,
            UsuarioRepository usuarioRepository,
            FilmeRepository filmeRepository,
            AvaliacaoRepository avaliacaoRepository,
            FatoAvaliacaoRepository fatoAvaliacaoRepository) {
        this.etl = etl;
        this.usuarioRepository = usuarioRepository;
        this.filmeRepository = filmeRepository;
        this.avaliacaoRepository = avaliacaoRepository;
        this.fatoAvaliacaoRepository = fatoAvaliacaoRepository;
    }

    @PostMapping(
        value = "/arquivos",
        consumes = "multipart/form-data"
    )
    @Transactional
    @Operation(
        summary = "Importar arquivos CSV",
        description = "Recebe os CSVs de usuários, filmes e avaliações, valida os dados e os importa.")
    public ResponseEntity<Map<String, Integer>> importar(
        @Parameter(description = "CSV de usuários: id,nome,idade,pais")
        @RequestParam("usuarios") MultipartFile usuarios,
        @Parameter(description = "CSV de filmes: id,titulo,genero,ano")
        @RequestParam("filmes") MultipartFile filmes,
        @Parameter(description = "CSV de avaliações: id,filmeId,nota,usuarioId,data")
        @RequestParam("avaliacoes") MultipartFile avaliacoes
    ) throws IOException {

        EtlMovieflix.CsvResult<EtlMovieflix.UsuarioImportacao> usuariosValidados =
            etl.validarUsuarios(usuarios);
        EtlMovieflix.CsvResult<EtlMovieflix.FilmeImportacao> filmesValidados =
            etl.validarFilmes(filmes);
        Set<Long> idsUsuarios = usuariosValidados.valid().stream()
            .map(EtlMovieflix.UsuarioImportacao::idOrigem)
            .collect(Collectors.toSet());
        Set<Long> idsFilmes = filmesValidados.valid().stream()
            .map(EtlMovieflix.FilmeImportacao::idOrigem)
            .collect(Collectors.toSet());
        EtlMovieflix.CsvResult<EtlMovieflix.AvaliacaoImportacao> avaliacoesValidadas =
            etl.validarAvaliacoes(
                avaliacoes,
                idsUsuarios,
                idsFilmes);

        List<Usuario> usuariosSalvos = usuarioRepository.saveAll(
            usuariosValidados.valid().stream()
                .map(EtlMovieflix.UsuarioImportacao::usuario)
                .toList());
        List<Filme> filmesSalvos = filmeRepository.saveAll(
            filmesValidados.valid().stream()
                .map(EtlMovieflix.FilmeImportacao::filme)
                .toList());

        Map<Long, Usuario> usuariosPorIdOrigem = new HashMap<>();
        for (int index = 0; index < usuariosSalvos.size(); index++) {
            long idOrigem = usuariosValidados.valid().get(index).idOrigem();
            usuariosPorIdOrigem.put(idOrigem, usuariosSalvos.get(index));
        }
        Map<Long, Filme> filmesPorIdOrigem = new HashMap<>();
        for (int index = 0; index < filmesSalvos.size(); index++) {
            long idOrigem = filmesValidados.valid().get(index).idOrigem();
            filmesPorIdOrigem.put(idOrigem, filmesSalvos.get(index));
        }

        List<Avaliacao> avaliacoesSalvas = avaliacoesValidadas.valid().stream()
            .map(importacao -> {
                Avaliacao avaliacao = new Avaliacao();
                avaliacao.setUsuario(usuariosPorIdOrigem.get(importacao.usuarioIdOrigem()));
                avaliacao.setFilme(filmesPorIdOrigem.get(importacao.filmeIdOrigem()));
                avaliacao.setNota(importacao.nota());
                return avaliacao;
            })
            .toList();
        List<Avaliacao> avaliacoesPersistidas =
            avaliacaoRepository.saveAll(avaliacoesSalvas);

        List<FatoAvaliacao> fatos = new ArrayList<>(avaliacoesPersistidas.size());
        for (int index = 0; index < avaliacoesPersistidas.size(); index++) {
            Avaliacao avaliacao = avaliacoesPersistidas.get(index);
            EtlMovieflix.AvaliacaoImportacao importacao =
                avaliacoesValidadas.valid().get(index);

            FatoAvaliacao fato = new FatoAvaliacao();
            fato.setIdAvaliacao(avaliacao.getId());
            fato.setUsuario(avaliacao.getUsuario().getNome());
            fato.setFilme(avaliacao.getFilme().getTitulo());
            fato.setNota(avaliacao.getNota());
            fato.setData(importacao.data());
            fatos.add(fato);
        }
        fatoAvaliacaoRepository.saveAll(fatos);

        Map<String, Integer> resultado = Map.of(
            "usuarios", usuariosValidados.valid().size(),
            "filmes", filmesValidados.valid().size(),
            "avaliacoes", avaliacoesValidadas.valid().size(),
            "fatos", fatos.size(),
            "usuariosRejeitados", usuariosValidados.rejected(),
            "filmesRejeitados", filmesValidados.rejected(),
            "avaliacoesRejeitadas", avaliacoesValidadas.rejected());

        return ResponseEntity.ok(resultado);
    }
}