#!/bin/bash
until psql -U "postgres" -c '\q'; do
  echo "Postgres is unavailable - sleeping"
  sleep 1
done
echo "Postgres is up - executing command"
sleep 2