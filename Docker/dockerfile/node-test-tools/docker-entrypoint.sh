#!/bin/bash

# get packages excluded from update for this container
. ${WORKSPACE}/Docker/dockerfile/node-test-tools/package-exclude

# ------------------------------------------------------------------------------
# compare packages.json the image is based on with current package.json in workspace 
printf "\n======> Sprawdzam aktualnosc zaleznosci w PACKAGE.JSON <=============="

OLD_PACKG_JSON="/var/source_packages/package.json"
NEW_PACKG_JSON="${WORKSPACE}/SmartLoc/package.json"

OLD_RUN_DEPS="$(sed '/^{/,/dependencies/d' $OLD_PACKG_JSON | sed '/}/,//d' | sed 's/[[:space:]]*//g')"
NEW_RUN_DEPS="$(sed '/^{/,/dependencies/d' $NEW_PACKG_JSON | sed '/}/,//d' | sed 's/[[:space:]]*//g')"

OLD_DEV_DEPS="$(sed '/^{/,/devDependencies/d' $OLD_PACKG_JSON | sed '/}/,//d' | sed 's/[[:space:]]*//g')"
NEW_DEV_DEPS="$(sed '/^{/,/devDependencies/d' $NEW_PACKG_JSON | sed '/}/,//d' | sed 's/[[:space:]]*//g')"


if [ "$OLD_DEV_DEPS" != "$NEW_DEV_DEPS" ] || [ "$OLD_RUN_DEPS" != "$NEW_RUN_DEPS" ] ; then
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
    cp "${WORKSPACE}/SmartLoc/package-lock.json" /

    cd /
    pwd
    npm install
    printf "\n======> NOWE ZALEZNOSCI ZAINSTALOWANO <===============================\n"

else
    printf "\n======> Zaleznosci w PACKAGE.JSON sa aktualne <=======================\n"
fi
    

# ------------------------------------------------------------------------------
# keep container alive or run command if there is one
if [ "$#" -eq 0 ]; then
    tail -f /dev/null
else
    exec "$@"
fi
