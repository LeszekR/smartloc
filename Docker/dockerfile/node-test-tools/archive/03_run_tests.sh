#!/bin/bash

EXCLUDE=( jsdoc yuidocjs )

# ------------------------------------------------------------------------------
# compare packages.json the image is based on with current package.json in workspace 
printf "\n======> SPRAWDZAM AKTUALNOSC ZALEZNOSCI W PACKAGE.JSON <=============\n"

OLD_PACKG_JSON="/var/source_packages/package.json"
NEW_PACKG_JSON="${WORKSPACE}/SmartLoc/package.json"
NEW_PACKG_LOCK_JSON="${WORKSPACE}/SmartLoc/package-lock.json"

OLD_DEV_DEPS="$(sed '/^{/,/devDep/d' $OLD_PACKG_JSON | sed '/}/,//d')"
NEW_DEV_DEPS="$(sed '/^{/,/devDep/d' $NEW_PACKG_JSON | sed '/}/,//d')"

if [ "$OLD_DEV_DEPS" != "$NEW_DEV_DEPS" ]; then
    printf "\n\
======================================================================================================\n\
======> Nowy package.json zawiera inne zaleznosci niz te, ktore sa aktualnie \n\
        zainstalowane w image: zarzur/node-testools. \n\
\n\
======> Aby skrocic czas testow zaktualizuj image zarzur/node-testools: \n\
        1. utworz skrocona wersje nowego package.json (tylko narzedzia do testow) w osobnym folderze, \n\
        2. uruchom bazowy image dla zarzur/node-testools montujac skrocony package.json w / , \n\
        3. skopiuj nowy package.json do /var/source_packages/ (aby porownywac w przyszlosci) \n\
        4. wykonaj npm install \n\
        5. zapisz nowy image zarzur/node-testools i usun stary. \n\
\n\
======> Instaluje nowe zaleznosci... <=================================================================\n\n"
        
    cp "$NEW_PACKG_JSON" /package.copy

    # remove tools superfluous for testing
    for DEP in "${EXCLUDE[@]}"; do
        echo ".. removing $DEP from /package.json"
        sed -i "/.*$DEP.*/d" /package.copy
    done

    # make it possible for sed to find the lines to replace in a moment
    sed -i 's/[[:space:]]/ /g' /package.copy

    # remove comma possibly left in the last line of each bracketed code block
    for BAD_LINE_B in $(grep -B 1 } /package.copy | grep -v } | grep , | sed 's/[[:space:]]/~~x/g'); do
        BAD_LINE="$(echo $BAD_LINE_B | sed 's/~~x/ /g')"
        GOOD_LINE="$(echo $BAD_LINE | sed 's/,$//g')"
        sed -i "s/$BAD_LINE/$GOOD_LINE/g" /package.copy
    done
    
    mv /package.copy /package.json
    cp "$NEW_PACKG_LOCK_JSON" /

    cd /
    pwd
    npm install
    printf "\n======> NOWE ZALEZNOSCI ZAINSTALOWANO <==============================================================\n"

else
    printf "\n======> ZALEZNOSCI W PACKAGE.JSON SA AKTUALNE <======================\n"
fi
    
    
# ------------------------------------------------------------------------------
# wait for postgres and database
printf "\n======> CZEKAM NA START POSTGRES I WCZYTANIE BAZY <=================="

TIMEOUT=45
START=$(date +%s)

while :
do
    if [ "$(curl -s http://smartloc/php/ci/is_db_ready.php)" = "0" ]; then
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


# ------------------------------------------------------------------------------
# run tests
cd "${WORKSPACE}"/SmartLoc;

CMD="/node_modules/.bin/$@"
${CMD[@]}
