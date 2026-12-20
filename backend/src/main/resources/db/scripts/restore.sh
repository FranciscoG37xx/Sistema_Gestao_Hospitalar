#!/usr/bin/env bash
# Restauro de uma cópia de segurança para uma base de dados (de preferência de teste)
# Uso:  ./restore.sh ficheiro_backup.sql [nome_da_base]
# ATENÇÃO: apaga e recria a base indicada. Não uses o nome da base de entrega por engano.
HOST="${DB_HOST:-localhost}"
USER="${DB_USER:-root}"
FILE="$1"
DB="${2:-hospital_teste}"
[ -f "$FILE" ] || { echo "Uso: ./restore.sh ficheiro_backup.sql [base]"; exit 1; }

echo "Vai APAGAR e recriar a base '$DB' em $HOST. Escreve o nome da base para confirmar:"
read -r CONF
[ "$CONF" = "$DB" ] || { echo "Cancelado."; exit 1; }

mysql -h "$HOST" -u "$USER" -p --default-character-set=utf8mb4 \
  -e "DROP DATABASE IF EXISTS \`$DB\`; CREATE DATABASE \`$DB\` CHARACTER SET utf8mb4; USE \`$DB\`; SOURCE $FILE;" \
  && echo "Restauro concluído em '$DB'" \
  || { echo "FALHOU o restauro"; exit 1; }
