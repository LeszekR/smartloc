<?php


if (isset($_POST['sam_nr_rej'])) {
    usunPozOdbioru($_POST['sam_nr_rej']);
}

//------------------------------------------------------------------------------
// ==> USUNĄĆ - funkcja tylko do testów
function usunPozOdbioru($nrRej) {

    require '../php/0000_baza_danych.php';

    $sql = 'UPDATE smartloc.wiadomosc 
            SET o_poz = NULL, c_poz = NULL
            WHERE samochod_id = $1';

    BazaPg::sqlZapytanie('usunPozOdbCzyt', $sql, array($nrRej));
}
