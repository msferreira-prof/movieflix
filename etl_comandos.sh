#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "$0")"

COMPOSE_FILE="compose.yaml"
ENV_FILE="movieflix.env"
SQL_FILE="dw_movieflix.sql"
DB_NAME="movieflix"

for file in "$COMPOSE_FILE" "$ENV_FILE" "$SQL_FILE"; do
  if [[ ! -f "$file" ]]; then
    echo "Arquivo necessário não encontrado: $file" >&2
    exit 1
  fi
done

read_env_value() {
  local name="$1"
  local line

  while IFS= read -r line || [[ -n "$line" ]]; do
    case "$line" in
      "$name="*)
        printf '%s' "${line#*=}"
        return 0
        ;;
    esac
  done < "$ENV_FILE"

  return 1
}

if ! DB_USER="$(read_env_value DB_USER)" || [[ -z "$DB_USER" ]]; then
  echo "DB_USER precisa estar definido em $ENV_FILE." >&2
  exit 1
fi

COMPOSE=(docker compose --env-file "$ENV_FILE" --file "$COMPOSE_FILE")

echo "Iniciando PostgreSQL e Movieflix para garantir as tabelas da aplicação..."
"${COMPOSE[@]}" up -d --build movieflix1

echo "Aguardando PostgreSQL..."
for attempt in {1..30}; do
  if "${COMPOSE[@]}" exec -T db \
      pg_isready -U "$DB_USER" -d "$DB_NAME" >/dev/null 2>&1; then
    break
  fi

  if [[ "$attempt" -eq 30 ]]; then
    echo "PostgreSQL não ficou pronto; verifique os logs com docker compose logs db." >&2
    exit 1
  fi

  sleep 1
done

echo "Aguardando as tabelas usuario, filme e avaliacao..."
for attempt in {1..30}; do
  if "${COMPOSE[@]}" exec -T db psql \
      -U "$DB_USER" \
      -d "$DB_NAME" \
      -tAc "SELECT to_regclass('public.usuario') IS NOT NULL
            AND to_regclass('public.filme') IS NOT NULL
            AND to_regclass('public.avaliacao') IS NOT NULL" |
      grep -qx "t"; then
    break
  fi

  if [[ "$attempt" -eq 30 ]]; then
    echo "As tabelas da aplicação não foram criadas; verifique os logs de movieflix1." >&2
    exit 1
  fi

  sleep 1
done

echo "Executando $SQL_FILE no banco configurado pelo Compose..."
"${COMPOSE[@]}" exec -T db psql \
  -v ON_ERROR_STOP=1 \
  -U "$DB_USER" \
  -d "$DB_NAME" \
  -f - \
  < "$SQL_FILE"

echo "Data warehouse e data marts configurados."
