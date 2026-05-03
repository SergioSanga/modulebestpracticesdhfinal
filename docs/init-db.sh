#!/bin/bash

set -e

IFS=',' read -ra DBS <<< "$POSTGRES_MULTIPLE_DATABASES"

for db in "${DBS[@]}"; do
  echo "Creating database: $db"
  psql -U "$POSTGRES_USER" -c "CREATE DATABASE $db;"
done