#!/bin/bash

# ten skrypt wykorzystywany jest przez:
# - smartloc-db-init.sh (przed wczytaniem bazy)
# - cypress-open-ci.sh (przed sprawdzeniem czy baza jest wczytana)

# czekam az postgres ruszy
TIMEOUT=25
PAUSE=1
START=`date +%s`
CURR=$START

while :
do
    CURR=`date +%s`
    echo `pg_isready -h postgres -d $BAZA`
    
    if [ $? = 0 ]; then
        break
    elif [ $(( $CURR - $START )) -lt $TIMEOUT ]; then
        sleep $PAUSE
    else
        echo "======> Postgres nie wystartował w czasie $TIMEOUT ms <======================="
        exit 1        
    fi
done

return 0