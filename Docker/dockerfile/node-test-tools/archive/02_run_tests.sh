#!/bin/bash

printf "\n======> CZEKAM NA START POSTGRES I WCZYTANIE BAZY <=================="

TIMEOUT=30000
START=$(date +%s)

while :
do
    if [ "$(curl -s http://smartloc/php/ci/is_db_ready.php)" = "0" ]; then
        printf "\n======> Baza zostala wczytana, ZACZYNAM TESTY <===========================\n"
        break
    elif [ $(( `date +%s` - $TIMEOUT )) -gt $START ]; then
        echo "\n======> Baza nie została wczytana w czasie $TIMEOUT ms <=================="
        exit 1
    else
        printf "\n... czekam na baze danych ..."
        sleep .5
    fi
done


# wykonanie testów
: WORKSPACE="${WORKSPACE:=/mnt/jenkins_workspace}"
cd "${WORKSPACE}"/SmartLoc;

CMD="/node_modules/.bin/$@"
${CMD[@]}
