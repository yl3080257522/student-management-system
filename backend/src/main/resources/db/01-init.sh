#!/bin/bash
set -e
mysql -uroot -p"$MYSQL_ROOT_PASSWORD" --default-character-set=utf8mb4 < /opt/sims/schema.sql
if [ -f /opt/sims/seed_bulk.sql ]; then
  mysql -uroot -p"$MYSQL_ROOT_PASSWORD" --default-character-set=utf8mb4 < /opt/sims/seed_bulk.sql
fi
if [ -f /opt/sims/patch_division.sql ]; then
  mysql -uroot -p"$MYSQL_ROOT_PASSWORD" --default-character-set=utf8mb4 < /opt/sims/patch_division.sql
fi
if [ -f /opt/sims/seed_graduate.sql ]; then
  mysql -uroot -p"$MYSQL_ROOT_PASSWORD" --default-character-set=utf8mb4 < /opt/sims/seed_graduate.sql
fi
