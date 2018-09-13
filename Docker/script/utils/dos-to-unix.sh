#!/bin/bash

FILE=$1

if [ "$FILE" = '' ] || [ ! -f $FILE ]; then
    echo "Podaj istniejacy plik jako parametr tego skryptu"
    exit 1
else
    cat $FILE | tr -d '\r' > ${FILE}_
    if [ -f "${FILE}_" ]; then
        rm $FILE
        mv ${FILE}_ $FILE
    fi
fi

exit 0