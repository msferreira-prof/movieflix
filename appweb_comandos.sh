#!/usr/bin/env bash
# criando a imagem docker da aplicação se ela existir
# cria uma rede entre os containers postgres e movieflix se necessario
# em seguida carrega o respectivo container 
# e publica a imagem no Docker Hub se ela foi criada

set -e

cd -- "$(dirname -- "$0")"

IMAGE="mcosferreira/movieflix:1.0"
APP_CONTAINER="movieflix"
DB_CONTAINER="postgres-movieflix"
DB_IMAGE="postgres:16"
NETWORK="movieflix-network"
ENV_FILE="movieflix.env"
IMAGE_CREATED=false
DB_NAME="movieflix"

read_env_value() {
    local name="$1"
    local line

    while IFS= read -r line || [ -n "$line" ]; do
        case "$line" in
            "$name="*)
                printf '%s' "${line#*=}"
                return 0
                ;;
        esac
    done < "$ENV_FILE"

    return 1
}

if ! DB_USER="$(read_env_value DB_USER)" ||
    ! DB_PASSWORD="$(read_env_value DB_PASSWORD)" ||
    ! DB_URL="$(read_env_value DB_URL)" ||
    [ -z "$DB_USER" ] ||
    [ -z "$DB_PASSWORD" ] ||
    [ -z "$DB_URL" ]; then
    echo "DB_URL, DB_USER e DB_PASSWORD precisam estar definidos em $ENV_FILE." >&2
    exit 1
fi

if [ "$DB_URL" != "jdbc:postgresql://$DB_CONTAINER:5432/$DB_NAME" ]; then
    echo "DB_URL deve apontar para $DB_CONTAINER:5432/$DB_NAME." >&2
    exit 1
fi

create_database_container() {
    docker run -d \
        --name "$DB_CONTAINER" \
        -e POSTGRES_DB="$DB_NAME" \
        -e POSTGRES_USER="$DB_USER" \
        -e POSTGRES_PASSWORD="$DB_PASSWORD" \
        --network "$NETWORK" \
        -p 5432:5432 \
        -v movieflix-postgres-data:/var/lib/postgresql/data \
        "$DB_IMAGE"
}


# 1. Imagem moveflix ser criada se nao existir
if ! docker image inspect "$IMAGE" >/dev/null 2>&1; then
    echo "Criando a imagem Movieflix..."
    docker build -f docker_files/Dockerfile -t "$IMAGE" .
    IMAGE_CREATED=true
else
    echo "Imagem Movieflix ja existe."
fi

# 2. Publicar no Docker Hub somente se a imagem foi criada
if [ "$IMAGE_CREATED" = true ]; then
    echo "Autenticando no Docker Hub..."
    docker login

    echo "Publicando imagem $IMAGE..."
    docker push "$IMAGE"

    echo "Imagem publicada com sucesso."
else
    echo "Publicação ignorada: imagem já existe localmente."
fi

# 3. Cria a rede entre para os dois containers se nao existir
if ! docker network inspect "$NETWORK" >/dev/null 2>&1; then
    echo "Criando rede Docker..."
    docker network create "$NETWORK"
else
    echo "Rede Docker ja existe."
fi

# 4. Cria ou inicia o container PostgreSQL-movieflix
if docker container inspect "$DB_CONTAINER" >/dev/null 2>&1; then
    DB_CONTAINER_ENV="$(docker inspect --format '{{range .Config.Env}}{{println .}}{{end}}' "$DB_CONTAINER")"
    DB_CONTAINER_RUNNING="$(docker inspect -f '{{.State.Running}}' "$DB_CONTAINER")"
    DB_CONTAINER_IMAGE="$(docker inspect -f '{{.Config.Image}}' "$DB_CONTAINER")"

    if [ "$DB_CONTAINER_IMAGE" != "$DB_IMAGE" ] ||
        [[ "$DB_CONTAINER_ENV" != *"POSTGRES_DB=$DB_NAME"* ||
        "$DB_CONTAINER_ENV" != *"POSTGRES_USER=$DB_USER"* ||
        "$DB_CONTAINER_ENV" != *"POSTGRES_PASSWORD=$DB_PASSWORD"* ]]; then
        if [ "$DB_CONTAINER_RUNNING" = "true" ]; then
            echo "O container PostgreSQL ativo usa configuração diferente; pare-o antes de recriá-lo." >&2
            exit 1
        fi

        echo "Recriando o container PostgreSQL com a configuração atual; o volume será preservado."
        docker rm "$DB_CONTAINER" >/dev/null
        create_database_container
    elif [ "$DB_CONTAINER_RUNNING" != "true" ]; then
        echo "Iniciando PostgreSQL-movieflix..."
        docker start "$DB_CONTAINER" >/dev/null
    else
        echo "PostgreSQL-movieflix ja esta ativo."
    fi
else
    echo "Criando PostgreSQL-movieflix..."
    create_database_container
fi

# 5. Conecta PostgreSQL na rede se nao estiver conectado
if ! docker inspect "$DB_CONTAINER" \
    --format '{{json .NetworkSettings.Networks}}' | grep -q "\"$NETWORK\""; then
    echo "Conectando PostgreSQL a rede..."
    docker network connect "$NETWORK" "$DB_CONTAINER"
fi

# 6. Aguarda o PostgreSQL aceitar conexoes
echo "Aguardando PostgreSQL..."
for attempt in {1..30}; do
    if docker exec "$DB_CONTAINER" pg_isready -U "$DB_USER" -d "$DB_NAME" >/dev/null 2>&1; then
        break
    fi

    if [ "$attempt" -eq 30 ]; then
        echo "PostgreSQL nao ficou pronto; logs do container:" >&2
        docker logs --tail 100 "$DB_CONTAINER" >&2
        exit 1
    fi

    sleep 1
done

# 7. Cria ou inicia o container Movieflix
if docker container inspect "$APP_CONTAINER" >/dev/null 2>&1; then
    APP_CONTAINER_ENV="$(docker inspect --format '{{range .Config.Env}}{{println .}}{{end}}' "$APP_CONTAINER")"
    APP_CONTAINER_RUNNING="$(docker inspect -f '{{.State.Running}}' "$APP_CONTAINER")"

    if [[ "$APP_CONTAINER_ENV" != *"DB_URL=$DB_URL"* ||
        "$APP_CONTAINER_ENV" != *"DB_USER=$DB_USER"* ||
        "$APP_CONTAINER_ENV" != *"DB_PASSWORD=$DB_PASSWORD"* ]]; then
        if [ "$APP_CONTAINER_RUNNING" = "true" ]; then
            echo "O container Movieflix ativo usa configuração diferente; pare-o antes de recriá-lo." >&2
            exit 1
        fi

        echo "Recriando o container Movieflix com a configuração atual."
        docker rm "$APP_CONTAINER" >/dev/null
    fi
fi

if ! docker container inspect "$APP_CONTAINER" >/dev/null 2>&1; then
    echo "Criando container Movieflix..."

    docker run -d \
        --name "$APP_CONTAINER" \
        --env-file "$ENV_FILE" \
        --network "$NETWORK" \
        -p 8080:8080 \
        "$IMAGE"

else
    echo "Container Movieflix ja existe."

    if ! docker inspect "$APP_CONTAINER" \
        --format '{{json .NetworkSettings.Networks}}' | grep -q "\"$NETWORK\""; then
        docker network connect "$NETWORK" "$APP_CONTAINER"
    fi

    if [ "$(docker inspect -f '{{.State.Running}}' "$APP_CONTAINER")" != "true" ]; then
        echo "Iniciando Movieflix..."
        docker start "$APP_CONTAINER"
    fi
fi

# 8. Exibir rede Docker
docker network inspect "$NETWORK"

# 9. Aguarda a aplicacao ficar pronta e testa a API
echo "Waiting for Movieflix API..."
for attempt in {1..30}; do
    if curl --fail --silent --show-error --max-time 2 http://localhost:8080/movieflix/api/filmes/alive; then
        echo
        break
    fi

    if [ "$(docker inspect -f '{{.State.Running}}' "$APP_CONTAINER")" != "true" ]; then
        echo "Movieflix parou durante a inicializacao; logs do container:" >&2
        docker logs --tail 100 "$APP_CONTAINER" >&2
        exit 1
    fi

    if [ "$attempt" -eq 10 ]; then
        echo "Movieflix nao respondeu apos 30 tentativas; logs do container:" >&2
        docker logs --tail 100 "$APP_CONTAINER" >&2
        exit 1
    fi

    sleep 1
done

# 10. Exibir imagens
docker images | grep movieflix

echo "Publicacao do Movieflix executada."
