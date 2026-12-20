#!/usr/bin/env bash
# Cópia de segurança da base de dados (CU012 / RNF04)
# Uso:  ./backup.sh [ficheiro_saida.sql]
# Pede a palavra-passe no terminal (não a escrevas no script nem no Git).
HOST="${DB_HOST:-localhost}"        # servidor da UA: estga-dev.clientes.ua.pt
USER="${DB_USER:-root}"
DB="${DB_NAME:-hospital}"
OUT="${1:-backup_${DB}_$(date +%Y%m%d_%H%M%S).sql}"

mysqldump -h "$HOST" -u "$USER" -p \
  --single-transaction --routines --default-character-set=utf8mb4 \
  --result-file="$OUT" "$DB" \
  && echo "Backup criado: $OUT" \
  || { echo "FALHOU o backup"; exit 1; }
