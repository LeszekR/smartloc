<?php

//------------------------------------------------------------------------------
function kompresja($tablica) {
    // redukcja wszystkich kolejnych liczb do przyrostów względem poprzednika
    // ==> ZROBIĆ ...

    // usunięcie 2 zer z każdego stringu z czasem
    // ==> ZROBIĆ ...
    
    // przetworzenie tablicy na string
    // ==> ZROBIĆ ...
    // $tekst = ...
    /*prowizorka - usunąć*/ $tekst = $tablica;
    
    // zapakowanie w zip-a
    // ==> ZROBIĆ ...
    /*prowizorka - usunąć*/ $zip = $tekst;

    return $zip;
}

//------------------------------------------------------------------------------
function rozpakuj($zip) {
    
    // rozpakowanie zip-a
    // ==> ZROBIĆ ...
    /*prowizorka - usunąć*/ $tekst = $zip;

    // tablica
    $tablica = explode("^", $tekst);
    
    // dodanie 2 zer do każdego stringu z czasem
    // ==> ZROBIĆ ...
    
    // zbudowanie pełnych liczb dla wszystkich czasów, x i y na podstawie przyrostów
    // ==> ZROBIĆ ...

    return $tablica;
}
