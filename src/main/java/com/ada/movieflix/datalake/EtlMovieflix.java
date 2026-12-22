package com.ada.movieflix.datalake;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public class EtlMovieflix {

    private static final Path DATA_DIR = Path.of("arquivos_dl_dw_dm");

    private record UsuarioCsv(long id, String nome, int idade, String pais) {
    }

    private record FilmeCsv(long id, String titulo, String genero, int ano) {
    }

    private record AvaliacaoCsv(long id, long filmeId, int nota, long usuarioId) {
    }

    private record CsvResult<T>(List<T> valid, int rejected) {
    }

    public static void main(String[] args) throws Exception {
        boolean dryRun = args.length == 1 && args[0].equals("--dry-run");
        if (args.length > 1 || (args.length == 1 && !dryRun)) {
            throw new IllegalArgumentException("Uso: EtlMovieflix [--dry-run]");
        }

        CsvResult<UsuarioCsv> usuarios = readCsv(
                DATA_DIR.resolve("users.csv"),
                "id,nome,idade,pais",
                fields -> new UsuarioCsv(
                        parseId(fields[0], "id"),
                        fields[1],
                        parseIdade(fields[2]),
                        fields[3]));
        CsvResult<FilmeCsv> filmes = readCsv(
                DATA_DIR.resolve("movies.csv"),
                "id,titulo,genero,ano",
                fields -> new FilmeCsv(
                        parseId(fields[0], "id"),
                        fields[1],
                        fields[2],
                        Integer.parseInt(fields[3])));
        CsvResult<AvaliacaoCsv> avaliacoes = readCsv(
                DATA_DIR.resolve("ratings.csv"),
                "id,filmeId,nota,usuarioId",
                fields -> new AvaliacaoCsv(
                        parseId(fields[0], "id"),
                        parseId(fields[1], "filmeId"),
                        Integer.parseInt(fields[2]),
                        parseId(fields[3], "usuarioId")));

        report("users.csv", usuarios);
        report("movies.csv", filmes);
        report("ratings.csv", avaliacoes);

        if (dryRun) {
            return;
        }

        String jdbcUrl = environmentOrDefault("DW_JDBC_URL", "jdbc:postgresql://localhost:5432/dw");
        String dbUser = environmentOrDefault("DW_DB_USER", "dw");
        String dbPassword = environmentOrDefault("DW_DB_PASSWORD", "dw");

        try (Connection connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)) {
            connection.setAutoCommit(false);
            try {
                insertUsuarios(connection, usuarios.valid());
                insertFilmes(connection, filmes.valid());
                insertAvaliacoes(connection, avaliacoes.valid());
                synchronizeIdentitySequence(connection, "usuario");
                synchronizeIdentitySequence(connection, "filme");
                synchronizeIdentitySequence(connection, "avaliacao");
                connection.commit();
            } catch (SQLException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        }

        System.out.printf(
                "Carga concluída: usuários=%d, filmes=%d, avaliações=%d.%n",
                usuarios.valid().size(),
                filmes.valid().size(),
                avaliacoes.valid().size());
    }

    private static <T> CsvResult<T> readCsv(
            Path file,
            String expectedHeader,
            Function<String[], T> rowMapper) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !lines.get(0).trim().equals(expectedHeader)) {
            throw new IOException("Cabeçalho inválido ou ausente em " + file
                    + "; esperado: " + expectedHeader);
        }

        int expectedColumns = expectedHeader.split(",", -1).length;
        List<T> validRows = new ArrayList<>();
        int rejectedRows = 0;

        for (int index = 1; index < lines.size(); index++) {
            String[] fields = Arrays.stream(lines.get(index).split(",", -1))
                    .map(String::trim)
                    .toArray(String[]::new);
            int lineNumber = index + 1;

            if (fields.length != expectedColumns) {
                reportRejected(file, lineNumber, "quantidade de colunas inválida");
                rejectedRows++;
                continue;
            }
            if (Arrays.stream(fields).anyMatch(EtlMovieflix::isNullOrBlank)) {
                reportRejected(file, lineNumber, "campo vazio ou NULL");
                rejectedRows++;
                continue;
            }

            try {
                validRows.add(rowMapper.apply(fields));
            } catch (IllegalArgumentException exception) {
                reportRejected(file, lineNumber, "valor inválido: " + exception.getMessage());
                rejectedRows++;
            }
        }

        return new CsvResult<>(List.copyOf(validRows), rejectedRows);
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

    private static boolean isNullOrBlank(String value) {
        return value.isBlank() || value.equalsIgnoreCase("NULL");
    }

    private static String environmentOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null ? defaultValue : value;
    }

    private static void report(String file, CsvResult<?> result) {
        System.out.printf("%s: %d válidos, %d rejeitados.%n",
                file, result.valid().size(), result.rejected());
    }

    private static void reportRejected(Path file, int lineNumber, String reason) {
        System.err.printf("%s linha %d rejeitada: %s.%n", file, lineNumber, reason);
    }

    private static void insertUsuarios(Connection connection, List<UsuarioCsv> usuarios) throws SQLException {
        String sql = """
                INSERT INTO usuario (id, nome, idade, pais) VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET nome = EXCLUDED.nome,
                    idade = EXCLUDED.idade,
                    pais = EXCLUDED.pais
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (UsuarioCsv usuario : usuarios) {
                statement.setLong(1, usuario.id());
                statement.setString(2, usuario.nome());
                statement.setInt(3, usuario.idade());
                statement.setString(4, usuario.pais());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void insertFilmes(Connection connection, List<FilmeCsv> filmes) throws SQLException {
        String sql = """
                INSERT INTO filme (id, titulo, genero, ano) VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET titulo = EXCLUDED.titulo, genero = EXCLUDED.genero, ano = EXCLUDED.ano
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (FilmeCsv filme : filmes) {
                statement.setLong(1, filme.id());
                statement.setString(2, filme.titulo());
                statement.setString(3, filme.genero());
                statement.setInt(4, filme.ano());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void insertAvaliacoes(
            Connection connection,
            List<AvaliacaoCsv> avaliacoes) throws SQLException {
        String sql = """
                INSERT INTO avaliacao (id, filme_id, nota, usuario_id) VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET filme_id = EXCLUDED.filme_id,
                    nota = EXCLUDED.nota,
                    usuario_id = EXCLUDED.usuario_id
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (AvaliacaoCsv avaliacao : avaliacoes) {
                statement.setLong(1, avaliacao.id());
                statement.setLong(2, avaliacao.filmeId());
                statement.setInt(3, avaliacao.nota());
                statement.setLong(4, avaliacao.usuarioId());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void synchronizeIdentitySequence(Connection connection, String table) throws SQLException {
        String sql = "SELECT setval(pg_get_serial_sequence('" + table
                + "', 'id'), COALESCE(MAX(id), 1), MAX(id) IS NOT NULL) FROM " + table;
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            result.next();
        }
    }
}
