#!/bin/bash

echo
echo '============== CZEKAM AZ WYSTARTUJE POSTGRES ============================';
echo


#. ../utils/wait-for-postgres.sh
#
#if [ ! $? = 0 ]; then
#    exit 1
#fi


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

echo
echo '============== ODTWARZAM BAZE rm_robocza_new ============================';
echo

# utworzenie i wczytanie bazy
psql -U postgres -c "CREATE USER rm SUPERUSER PASSWORD \'$PASS_DB_RM\';";
psql -U postgres -c "CREATE ROLE rm WITH LOGIN;";
psql -U postgres -c "CREATE USER pg PASSWORD \'$PASS_DB\';";
psql -U postgres -c "CREATE ROLE pg WITH LOGIN;";

cd /tmp/db;
psql -U postgres -c "CREATE DATABASE rm_robocza_new;";
psql rm_robocza_new < rm_robocza_new.sql -U postgres 1>/dev/null;

psql -U postgres -d rm_robocza_new -c "GRANT ALL ON SCHEMA smartloc TO pg;";

echo
echo '============== BAZA ZOSTAŁA ODTWORZONA ==================================';
echo

exit 0