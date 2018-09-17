#!/bin/bash
set -e

export "DOCUMENT_ROOT=${WORKSPACE}"
#export "$_SERVER['DOCUMENT_ROOT']=Marianek_kulka"

#>>>>>>>>>>>>>>>>>>>>>>>>>>
echo "DOCUMENT_ROOT: $(printenv | grep DOCUMENT_ROOT)"
/usr/bin/php ${WORKSPACE}/SmartLoc/src/php/ci/is_db_ready.php
echo
echo "AA--------------"
#<<<<<<<<<<<<<<<<<<<<<<<<<<

# ------------------------------------------------------------------------------
# set workspace location for this run
sed -i "s|WORKSP|${WORKSPACE}|g" /phpunit.xml

# ------------------------------------------------------------------------------
# wait for postgres and database
printf "\n======> CZEKAM NA START POSTGRES I WCZYTANIE BAZY <=================="

TIMEOUT=45
START=$(date +%s)

while :
do
    if [ "$(/usr/bin/php ${WORKSPACE}/SmartLoc/src/php/ci/is_db_ready.php)" = "0" ]; then
        printf "\n======> Baza zostala wczytana, ZACZYNAM TESTY <======================\n\n"
        break
    elif [ $(( `date +%s` - $TIMEOUT )) -gt $START ]; then
        printf "\n======> Baza nie została wczytana w czasie $TIMEOUT s <==============\n\n"
        exit 1
    else
        printf "\n... czekam na baze danych ..."
        sleep 1
    fi
done


# ------------------------------------------------------------------------------
# run tests
CMD="/root/.composer/vendor/bin/$@"
exec "${CMD[@]}"