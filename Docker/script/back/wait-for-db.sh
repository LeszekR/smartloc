#!/bin/bash

printf "\n======> CZEKAM NA START POSTGRES I WCZYTANIE BAZY <=================="

TIMEOUT=30000
START=$(date +%s)

while :
do
    if [ "$(curl -s http://smartloc/php/ci/is_db_ready.php)" = "0" ]; then
        printf "\n======> Baza zostala wczytana\n"
        break
    elif [ $(( `date +%s` - $TIMEOUT )) -gt $START ]; then
        echo "======> Baza nie została wczytana w czasie $TIMEOUT ms <=================="
        exit 1
    else
        printf "... czekam na baze danych ... \n"
        sleep 1
    fi
done

# wait for PostgreSQL to start & db to be restored
#printf "\n======> CZEKAM NA START POSTGRES I WCZYTANIE BAZY <=================="
#
#TIMEOUT=5000
#START=$(date +%s)
#DB_FAILED=0
#
#while [ $(( `date +%s` - $TIMEOUT )) -lt $START ]; do
#
#    curl -s http://smartloc/php/ci/is_db_ready.php
#
#    if [ "$?" != "0" ]; then
#        printf "... czekam na baze danych ... \n"
#        sleep 1
#    else
#        DB_FAILED=1
#        printf "\n======> Baza zostala wczytana\n"
#        break
#    fi
#done
#
#if [ $DB_FAILED -eq 0 ]; then
#    echo "======> Baza nie została wczytana w czasie $TIMEOUT s <=================="
#    exit 1
#fi

