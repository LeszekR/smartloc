<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
function recDbPosition($samochod_id, $x, $y, $c) {
    $columns = "samochod_id, x, y, c";
    $params = "$1, $2, $3, $4";
    $values = array($samochod_id, $x, $y, $c);
    return sqlIndeksInsert('zapiszPozycje', "smartloc.pozycja", $columns, $params, $values);
}

//------------------------------------------------------------------------------
function recDbTextMsg($samochod_id, $nadawca, $do_kierowcy, $n_poz, $o_poz, $msg, $pic) {
    $columns = "samochod_id, do_kierowcy, nadawca, n_poz, o_poz, tresc, zdjecie";
    $params = '$1, $2, $3, $4, $5, $6, $7';
    $values = array($samochod_id, $nadawca, $do_kierowcy, $n_poz, $o_poz, $msg, $pic);
    sqlInsert('wiadomosc', 'smartloc.wiadomosc', $columns, $params, $values);
}

//------------------------------------------------------------------------------

