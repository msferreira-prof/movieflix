package com.ada.movieflix.service;

import com.ada.movieflix.entity.Avaliacao;
import com.ada.movieflix.entity.Filme;
import com.ada.movieflix.entity.Usuario;
import com.ada.movieflix.repository.AvaliacaoRepository;
import com.ada.movieflix.repository.FilmeRepository;
import com.ada.movieflix.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class ImportacaoService {

    private final UsuarioRepository usuarioRepository;
    private final FilmeRepository filmeRepository;
    private final AvaliacaoRepository avaliacaoRepository;

    public ImportacaoService(
            UsuarioRepository usuarioRepository,
            FilmeRepository filmeRepository,
            AvaliacaoRepository avaliacaoRepository) {

        this.usuarioRepository = usuarioRepository;
        this.filmeRepository = filmeRepository;
        this.avaliacaoRepository = avaliacaoRepository;
    }

    @Transactional
    public Map<String, Integer> importar(
            MultipartFile arquivoUsuarios,
            MultipartFile arquivoFilmes,
            MultipartFile arquivoAvaliacoes) throws IOException {

        Map<Long, Usuario> usuarios = new HashMap<>();
        Map<Long, Filme> filmes = new HashMap<>();
        List<Avaliacao> avaliacoes = new ArrayList<>();

        // 1. Processar usuários
        for (String[] linha : lerCsv(arquivoUsuarios, 4)) {
            Usuario usuario = new Usuario();

            usuario.setId(Long.valueOf(linha[0]));
            usuario.setNome(linha[1]);
            usuario.setIdade(linha[2] != null ? Integer.valueOf(linha[2]) : null);
            usuario.setPais(linha[3]);

            if (usuarios.putIfAbsent(
                    usuario.getId(), usuario) != null) {
                throw new IllegalArgumentException(
                    "Usuário duplicado: " + usuario.getId());
            }
        }

        // 2. Processar filmes
        for (String[] linha : lerCsv(arquivoFilmes, 4)) {
            Filme filme = new Filme();

            filme.setId(Long.valueOf(linha[0]));
            filme.setTitulo(linha[1]);
            filme.setGenero(linha[2]);
            filme.setAno(Integer.valueOf(linha[3]));
            
            if (filmes.putIfAbsent(
                    filme.getId(), filme) != null) {
                throw new IllegalArgumentException(
                    "Filme duplicado: " + filme.getId());
            }
        }

        // 3. Processar avaliações
        Set<Long> idsAvaliacoes = new HashSet<>();

        for (String[] linha : lerCsv(arquivoAvaliacoes, 5)) {

            Long id = Long.valueOf(linha[0]);
            Long filmeId = Long.valueOf(linha[1]);

            BigDecimal nota = new BigDecimal(linha[3]);

            if (nota.compareTo(BigDecimal.ZERO) < 0 ||
                nota.compareTo(BigDecimal.valueOf(5)) > 0) {
                throw new IllegalArgumentException(
                    "Nota inválida na avaliação " + id);
            }

            Long usuarioId = Long.valueOf(linha[2]);

            if (!idsAvaliacoes.add(id)) {
                throw new IllegalArgumentException(
                    "Avaliação duplicada: " + id);
            }

            Usuario usuario = usuarios.get(usuarioId);
            Filme filme = filmes.get(filmeId);

            if (usuario == null || filme == null) {
                throw new IllegalArgumentException(
                    "Relacionamento inválido na avaliação " + id);
            }

            Avaliacao avaliacao = new Avaliacao();

            avaliacao.setId(id);    
            avaliacao.setUsuario(usuario);
            avaliacao.setFilme(filme);
            avaliacao.setNota(nota);

            avaliacoes.add(avaliacao);
        }

        // 4. Persistir na ordem dos relacionamentos
        usuarioRepository.saveAll(usuarios.values());
        filmeRepository.saveAll(filmes.values());
        avaliacaoRepository.saveAll(avaliacoes);

        return Map.of(
            "usuarios", usuarios.size(),
            "filmes", filmes.size(),
            "avaliacoes", avaliacoes.size()
        );
    }

    private List<String[]> lerCsv(
            MultipartFile arquivo,
            int quantidadeColunas) throws IOException {

        List<String[]> registros = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                    arquivo.getInputStream(),
                    StandardCharsets.UTF_8))) {

            // Ignora o cabeçalho
            reader.readLine();

            String linha;

            while ((linha = reader.readLine()) != null) {

                if (linha.isBlank()) {
                    continue;
                }

                String[] colunas = linha.split(",", -1);

                if (colunas.length != quantidadeColunas) {
                    throw new IllegalArgumentException(
                        "Quantidade inválida de colunas: " + linha);
                }

                registros.add(colunas);
            }
        }

        return registros;
    }
}

