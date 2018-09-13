#!/bin/bash

printf "\n============== CZEKAM AZ WYSTARTUJE POSTGRES =======================\n"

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
        echo "=====> Postgres nie wystartował w czasie $TIMEOUT s"; echo
        exit 11
    fi
done
echo "=====> Postgres wystartowal"


printf "\n============== ODTWARZAM BAZE DANYCH ===============================\n"

psql -U postgres -c "CREATE USER rm"
psql -U postgres -c "CREATE USER pg PASSWORD '$PASS_DB'"

echo '... wczytuje dump bazy ...'
DUMP=`find "${WORKSPACE:-/mnt/src}"/Baza -type f -name *.zip | head -1`
unzip -cqa -P "${PASS_DB}" "${DUMP}" | psql -U postgres 1>/dev/null

psql -U postgres -d rm_robocza_new -c "GRANT ALL ON SCHEMA smartloc TO pg"

if [ ! "$?" = "0" ]; then
    echo "=====> BLAD wczytania bazy danych"
    echo "=====> POSTGRES NIE ZOSTAL UTWORZONY ==============================="
    exit 12
fi


printf "\n============== BAZA ZOSTAŁA ODTWORZONA =============================\n"

exit 0