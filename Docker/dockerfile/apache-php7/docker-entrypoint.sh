#!/bin/bash

# get packages excluded from update for this container
# here EXCLUDE variable is set
. ${WORKSPACE}/Docker/dockerfile/apache-php7/composer-exclude

# ------------------------------------------------------------------------------
# compare composer.json the image is based on with current composer.json in workspace 
printf "\n======> Sprawdzam aktualnosc zaleznosci w COMPOSER.JSON <=============="

OLD_COMPSR_JSON="/var/source_packages/composer.json"
NEW_COMPSR_JSON="${WORKSPACE}/SmartLoc/composer.json"

OLD_RUN_DEPS="$(sed '/^{/,/require/d' $OLD_COMPSR_JSON | sed '/}/,//d' | sed 's/[[:space:]]*//g')"
NEW_RUN_DEPS="$(sed '/^{/,/require/d' $NEW_COMPSR_JSON | sed '/}/,//d' | sed 's/[[:space:]]*//g')"

OLD_DEV_DEPS="$(sed '/^{/,/require-dev/d' $OLD_COMPSR_JSON | sed '/}/,//d' | sed 's/[[:space:]]*//g')"
NEW_DEV_DEPS="$(sed '/^{/,/require-dev/d' $NEW_COMPSR_JSON | sed '/}/,//d' | sed 's/[[:space:]]*//g')"

## >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
#echo composer-exclude
#echo "${EXCLUDE}"
#echo require
#echo $OLD_RUN_DEPS > /mnt/src/smartloc/old-run.txt
#echo $NEW_RUN_DEPS > /mnt/src/smartloc/new-run.txt
#echo $OLD_RUN_DEPS
#echo $NEW_RUN_DEPS
#echo require-dev
#echo $OLD_DEV_DEPS > /mnt/src/smartloc/old-dev.txt
#echo $NEW_DEV_DEPS > /mnt/src/smartloc/new-dev.txt
#echo $OLD_DEV_DEPS
#echo $NEW_DEV_DEPS
#echo
## <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<


# update dependencies
if [ "$OLD_DEV_DEPS" != "$NEW_DEV_DEPS" ] || [ "$OLD_RUN_DEPS" != "$NEW_RUN_DEPS" ] ; then
    printf "\n\
======================================================================================================\n\
======> Nowy composer.json zawiera inne zaleznosci niz te, ktore sa aktualnie \n\
        zainstalowane w image: zarzur/apache-php7.0. \n\
\n\
======> Aby skrocic czas testow zaktualizuj image zarzur/apache-php7.0 => np. tak: \n\
        1. utworz skrocona wersje nowego composer.json (tylko narzedzia do testow) w osobnym folderze, \n\
        2. uruchom bazowy image dla zarzur/node-testools montujac skrocony composer.json w / , \n\
        3. skopiuj nowy composer.json do /var/source_packages/ (aby porownywac w przyszlosci) \n\
        4. wykonaj composer install \n\
        5. zapisz nowy image zarzur/apache-php7.0 i usun stary. \n\
\n\
======> Instaluje nowe zaleznosci... <=================================================================\n\n"

        
    cp "$NEW_COMPSR_JSON" /composer.copy

    # remove tools superfluous for testing
    # variable EXCLUDE is set at the beginning of this script by reading external file    
    for DEP in "${EXCLUDE[@]}"; do
        echo ".. removing $DEP from /composer.json"
        sed -i "/.*$DEP.*/d" /composer.copy
    done

    # make it possible for sed to find the lines to replace
    sed -i 's/[[:space:]]/ /g' /composer.copy

    # remove comma possibly left in the last line of each bracketed code block
    for BAD_LINE_B in $(grep -B 1 } /composer.copy | grep -v } | grep , | sed 's/[[:space:]]/~~x/g'); do
        BAD_LINE="$(echo $BAD_LINE_B | sed 's/~~x/ /g')"
        GOOD_LINE="$(echo $BAD_LINE | sed 's/,$//g')"
        sed -i "s/$BAD_LINE/$GOOD_LINE/g" /composer.copy
    done
    
    mv /composer.copy /composer.json
    cp "${WORKSPACE}/SmartLoc/composer.lock" /

    cd /
    pwd
    composer install
    printf "\n======> NOWE ZALEZNOSCI ZAINSTALOWANO <===============================\n"

else
    printf "\n======> Zaleznosci w COMPOSER.JSON sa aktualne <=======================\n"
fi    

# ------------------------------------------------------------------------------
# link sources to www
ln -s "${WORKSPACE}"/SmartLoc/src /var/www/smartloc
chmod -R +rx /var/www/smartloc

# ------------------------------------------------------------------------------
# set error reporting
PHP_ERROR_REPORTING=${PHP_ERROR_REPORTING:-"E_ALL"}
sed -ri 's/^display_errors\s*=\s*Off/display_errors = On/g' /etc/php/7.0/apache2/php.ini
sed -ri 's/^display_errors\s*=\s*Off/display_errors = On/g' /etc/php/7.0/cli/php.ini
sed -ri "s/^error_reporting\s*=.*$//g" /etc/php/7.0/apache2/php.ini
sed -ri "s/^error_reporting\s*=.*$//g" /etc/php/7.0/cli/php.ini
echo "error_reporting = $PHP_ERROR_REPORTING" >> /etc/php/7.0/apache2/php.ini
echo "error_reporting = $PHP_ERROR_REPORTING" >> /etc/php/7.0/cli/php.ini

# Apache gets grumpy about PID files pre-existing, so remove them:
rm -f /var/run/apache2/apache2.pid

# >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
echo "arg no: $#"
echo "args: $@"
# <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<


if [ "$#" -eq "0" ]; then
    source /etc/apache2/envvars && exec /usr/sbin/apache2 -DFOREGROUND
else
    echo "running args ==>"
    exec $@
#    tail -f /dev/null
fi