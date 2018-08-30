# docker exec wymaga skryptu bez wywołania shell => zakomentowałem: #!/bin/bash

#set -e

#host="$1"
#shift
#cmd="$@"

# until PGPASSWORD=$POSTGRES_PASSWORD psql -h "$host" -U "postgres" -c '\q'; do
until psql -U "postgres" -c '\q'; do
  echo "Postgres is unavailable - sleeping"
  sleep 1
done

echo "Postgres is up - executing command"
#exec $cmd