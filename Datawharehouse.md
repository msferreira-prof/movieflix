# APIs

# Importação de Arquivos

POST http://localhost:8080/movieflix/api/importacao/arquivos
Content-Type: multipart/form-data

## Request

### Body (multipart/form-data)

This endpoint expects a multipart form with multiple files.

- `filmes` (file, required)
- `usuarios` (file, required)
- `avaliacoes` (file, required)

## Response

### 200

Successful response

## Exemplos

**Request**

```json
{
  "avaliacoes": "<file: string>",
  "filmes": "<file: string>",
  "usuarios": "<file: string>"
}
```

**Response**

```json
{}
```

# Avaliações por País

GET http://localhost:8080/movieflix/api/consultas/avaliacoes-por-pais

Reference: https://marcos-s-ferreira-s-team.docs.buildwithfern.com/movieflix/avaliacoes-por-pais

## Response

### 200

Successful response

## Exemplos

**Response**

```json
{}
```

# Avaliações por Filme

GET http://localhost:8080/movieflix/api/consultas/avaliacoes-por-filme

Reference: https://marcos-s-ferreira-s-team.docs.buildwithfern.com/movieflix/avaliacoes-por-filme

## Response

### 200

Successful response

## Exemplos

**Response**

```json
{}
```

# Top 10 Filmes por Gênero

GET http://localhost:8080/movieflix/api/consultas/top-10-filmes-por-genero

Reference: https://marcos-s-ferreira-s-team.docs.buildwithfern.com/movieflix/top-10-filmes-por-genero

## Response

### 200

Successful response

## Exemplos

**Response**

```json
{}
```

# Avaliações por Filme (Analítica)

GET http://localhost:8080/movieflix/api/consultas/analitica/avaliacoes-por-filme

Reference: https://marcos-s-ferreira-s-team.docs.buildwithfern.com/movieflix/avaliacoes-por-filme-analitica

## Response

### 200

Successful response

## Exemplos

**Response**

```json
{}
```