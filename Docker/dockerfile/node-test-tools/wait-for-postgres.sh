#!/bin/bash

# ------------------------------------------------------------------------------
# find out whether to wait for db to start
# - in case of unit tests run-..-tests.sh should be called without '-w'
# - in case of functional tests run-..-tests.sh should be called with '-w' option
WAIT_FOR_DB=2
while getopts "wn" o; do
    case "${o}" in
	w)
	    WAIT_FOR_DB=0
	    ;;
	n)
	    WAIT_FOR_DB=1
	    ;;
    esac
done
shift $((OPTIND-1))

# ------------------------------------------------------------------------------
# check if any command has been passed to run-..-tests.sh
if [ $WAIT_FOR_DB -eq 2 ]; then
    printf "\n======> Dla run-..-tests.sh nie podano parametru -n ani -w, ktory okresla czy czekac na start bazy danych.\n"
    exit 2
elif [ $# = 0 ]; then
    printf "\n======> Nie podano komendy ani parametrów do testów (np. '.. run-node-tests.sh -n karma start karma.conf.ci.js').\n"
    exit 1
fi
    
# ------------------------------------------------------------------------------
# wait for postgres and database
if [ $WAIT_FOR_DB -eq 0 ]; then

    printf "\n======> CZEKAM NA START POSTGRES I WCZYTANIE BAZY <=================="

    TIMEOUT=45
    START=$(date +%s)

    while :
    do

        # WAIT_FOR_DB_CMD has to be supplied by parent script which includes this one (like 'run-..-tests.sh')       
        if [ "`${WAIT_FOR_DB_CMD[@]}`" = "0" ]; then
            printf "\n======> Baza zostala wczytana, ZACZYNAM TESTY <===========================\n\n"
            break
        elif [ $(( `date +%s` - $TIMEOUT )) -gt $START ]; then
            printf "\n======> Baza nie została wczytana w czasie $TIMEOUT s <=====================\n\n"
            exit 1
        else
            printf "\n... czekam na baze danych ..."
            sleep 1
        fi
    done
fi

return 0