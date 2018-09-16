#!/bin/bash

for FILE in $@ ;do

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
done

exit 0