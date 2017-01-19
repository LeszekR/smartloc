<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
function recordPosition($samochod_id, $c, $x, $y) {
    $columns = "samochod_id, c, x, y";
    $params = "$1, $2, $3, $4";
    $values = array($samochod_id, $c, $x, $y);
    return sqlIndeksInsert('zapiszPozycje', "smartloc.pozycja", $columns, $params, $values);
}

//------------------------------------------------------------------------------
function recordTextMsg($samochod_id, $od_kierowcy, $nadawca, $n_poz, $o_poz, $msg, $pic) {
    $columns = "samochod_id, od_kierowcy, nadawca, n_poz, o_poz, tresc, zdjecie";
    $params = '$1, $2, $3, $4, $5, $6, $7';
    $values = array($samochod_id, $od_kierowcy, $nadawca, $n_poz, $o_poz, $msg, $pic);
    sqlInsert('wiadomosc', 'smartloc.wiadomosc', $columns, $params, $values);
}

//------------------------------------------------------------------------------

