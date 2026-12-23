package com.ada.movieflix.datalake;

import com.ada.movieflix.entity.Avaliacao;
import com.ada.movieflix.entity.Filme;
import com.ada.movieflix.entity.Usuario;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/*
    Esta classe é responsável por realizar a validação dos arquivos CSV de usuários, filmes e avaliações.
    Ela lê os arquivos CSV, valida os dados e retorna os registros válidos e a quantidade de registros rejeitados.
    A validação inclui:
    - Verificação do cabeçalho do arquivo CSV.
    - Verificação da quantidade de colunas.
    - Verificação de campos vazios ou nulos.
    - Validação de tipos de dados (ex: id deve ser maior que zero, idade deve estar entre 0 e 150, nota deve estar entre 0 e 5).
    - Verificação de duplicidade de IDs.
*/
@Component
public class EtlMovieflix {

    private static final Logger logger = LoggerFactory.getLogger(EtlMovieflix.class);

    public record CsvResult<T>(List<T> valid, int rejected) {
        public CsvResult {
            valid = List.copyOf(valid);
        }
    }

    public CsvResult<Usuario> validarUsuarios(MultipartFile arquivo) throws IOException {
        Set<Long> ids = new HashSet<>();
        return readCsv(arquivo, "id,nome,idade,pais", fields -> {
            long id = parseId(fields[0], "id");
            int idade = parseIdade(fields[2]);
            if (!ids.add(id)) {
                throw new IllegalArgumentException("Id de usuário duplicado: " + id);
            }

            Usuario usuario = new Usuario();
            usuario.setId(id);
            usuario.setNome(fields[1]);
            usuario.setIdade(idade);
            usuario.setPais(fields[3]);
            return usuario;
        });
    }

    public CsvResult<Filme> validarFilmes(MultipartFile arquivo) throws IOException {
        Set<Long> ids = new HashSet<>();
        return readCsv(arquivo, "id,titulo,genero,ano", fields -> {
            long id = parseId(fields[0], "id");
            int ano = Integer.parseInt(fields[3]);
            if (!ids.add(id)) {
                throw new IllegalArgumentException("Id de filme duplicado: " + id);
            }

            Filme filme = new Filme();
            filme.setId(id);
            filme.setTitulo(fields[1]);
            filme.setGenero(fields[2]);
            filme.setAno(ano);
            return filme;
        });
    }

    public CsvResult<Avaliacao> validarAvaliacoes(
            MultipartFile arquivo,
            List<Usuario> usuarios,
            List<Filme> filmes) throws IOException {
        Map<Long, Usuario> usuariosPorId = new HashMap<>();
        usuarios.forEach(usuario -> usuariosPorId.put(usuario.getId(), usuario));
        Map<Long, Filme> filmesPorId = new HashMap<>();
        filmes.forEach(filme -> filmesPorId.put(filme.getId(), filme));
        Set<Long> ids = new HashSet<>();

        return readCsv(arquivo, "id,filmeId,nota,usuarioId", fields -> {
            long id = parseId(fields[0], "id");
            long filmeId = parseId(fields[1], "filmeId");
            BigDecimal nota = new BigDecimal(fields[2]);
            long usuarioId = parseId(fields[3], "usuarioId");

            if (nota.compareTo(BigDecimal.ZERO) < 0
                    || nota.compareTo(BigDecimal.valueOf(5)) > 0) {
                throw new IllegalArgumentException("Nota deve estar entre 0 e 5");
            }
            Usuario usuario = usuariosPorId.get(usuarioId);
            Filme filme = filmesPorId.get(filmeId);
            if (usuario == null || filme == null) {
                throw new IllegalArgumentException("Usuário ou filme não encontrado");
            }
            if (!ids.add(id)) {
                throw new IllegalArgumentException("Id de avaliação duplicado: " + id);
            }

            Avaliacao avaliacao = new Avaliacao();
            avaliacao.setId(id);
            avaliacao.setFilme(filme);
            avaliacao.setNota(nota);
            avaliacao.setUsuario(usuario);
            return avaliacao;
        });
    }

    private <T> CsvResult<T> readCsv(
            MultipartFile arquivo,
            String expectedHeader,
            Function<String[], T> rowMapper) throws IOException {
        String nomeArquivo = arquivo.getOriginalFilename() == null
                ? "arquivo"
                : arquivo.getOriginalFilename();
        List<T> validRows = new ArrayList<>();
        int rejectedRows = 0;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                arquivo.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null || !header.trim().equals(expectedHeader)) {
                throw new IOException("Cabeçalho inválido ou ausente em " + nomeArquivo
                        + "; esperado: " + expectedHeader);
            }

            int expectedColumns = expectedHeader.split(",", -1).length;
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", -1);
                for (int index = 0; index < fields.length; index++) {
                    fields[index] = fields[index].trim();
                }

                String reason = null;
                if (fields.length != expectedColumns) {
                    reason = "Quantidade de colunas inválida";
                } else if (hasEmptyField(fields)) {
                    reason = "Campo vazio ou NULL";
                } else {
                    try {
                        validRows.add(rowMapper.apply(fields));
                    } catch (IllegalArgumentException exception) {
                        reason = "Valor inválido: " + exception.getMessage();
                    }
                }

                if (reason != null) {
                    logger.warn("{} linha {} rejeitada: {}", nomeArquivo, lineNumber, reason);
                    rejectedRows++;
                }
            }
        }

        return new CsvResult<>(validRows, rejectedRows);
    }

    private static long parseId(String value, String fieldName) {
        long id = Long.parseLong(value);
        if (id <= 0) {
            throw new IllegalArgumentException(fieldName + " deve ser maior que zero");
        }
        return id;
    }

    private static int parseIdade(String value) {
        int idade = Integer.parseInt(value);
        if (idade < 0 || idade > 150) {
            throw new IllegalArgumentException("idade deve estar entre 0 e 150");
        }
        return idade;
    }

    private static boolean hasEmptyField(String[] fields) {
        for (String field : fields) {
            if (field.isBlank() || field.equalsIgnoreCase("NULL")) {
                return true;
            }
        }
        return false;
    }
}
