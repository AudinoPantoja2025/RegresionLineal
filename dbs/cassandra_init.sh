#!/bin/bash
set -e

echo "Esperando a que Cassandra esté disponible..."
until cqlsh cassandra -e "describe cluster" 2>/dev/null; do
  sleep 5
done

echo "Ejecutando script de inicialización..."
cqlsh cassandra -f /docker-entrypoint-initdb.d/init.cql

echo "Cassandra inicializada correctamente"
