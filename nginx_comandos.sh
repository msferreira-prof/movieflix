#!/usr/bin/env bash

set -e

cd -- "$(dirname -- "$0")"

ENV_FILE="movieflix.env"
COMPOSE_FILE="compose.yaml"
DB_VOLUME="src_pgdata"


# 1. Verifica se o volume do Docker existe; caso contrário, cria
if ! docker volume inspect "$DB_VOLUME" >/dev/null 2>&1; then
    docker volume create "$DB_VOLUME" >/dev/null
fi

# 2. Inicia os serviços do Docker Compose
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" up -d --build

# 3. Testa a API do Movieflix através do Nginx
echo "Testa a API do Movieflix através do Nginx..."
for attempt in {1..30}; do

    # 3.1 Se a API responder, encerra o loop    
    if curl --fail --silent --max-time 2 http://localhost:8080/movieflix/api/filmes/alive; then
        echo
        break
    fi

    # 3.2 Se a API não responder após 30 tentativas, exibe os logs do Compose e encerra com erro
    if [ "$attempt" -eq 30 ]; then
        echo "Nginx/API não respondeu após 30 tentativas; logs do Compose:" >&2
        echo "----------------------------------------" >&2
        docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" logs --tail 100 >&2
        exit 1
    fi

    sleep 1
done

# 4. Exibe o status dos serviços
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" ps
