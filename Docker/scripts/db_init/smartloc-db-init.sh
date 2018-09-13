#!/bin/bash

echo
echo '============== CZEKAM AZ WYSTARTUJE POSTGRES ============================';

# czekam az postgres ruszy
TIMEOUT=25
PAUSE=1
START=`date +%s`
CURR=$START

while :
do
    CURR=`date +%s`
    echo `pg_isready`
    
    if [ $? = 0 ]; then
        break
    elif [ $(( $CURR - $START )) -lt $TIMEOUT ]; then
        sleep $PAUSE
    else
        echo "Postgres nie wystartował w czasie $TIMEOUT s"
        exit 1        
    fi
done

echo '============== ODTWARZAM BAZE rm_robocza_new ============================';

# utworzenie i wczytanie bazy
psql -U postgres -c "CREATE USER rm SUPERUSER PASSWORD '$PASS_DB_RM';";
psql -U postgres -c "CREATE USER pg PASSWORD '$PASS_DB';";
echo '... wczytuje dump bazy ...'
psql -U postgres -f /docker-entrypoint-initdb.d/db-dump 1>/dev/null;
psql -U postgres -d rm_robocza_new -c "GRANT ALL ON SCHEMA smartloc TO pg;";

echo '============== BAZA ZOSTAŁA ODTWORZONA ==================================';
echo

exit 0