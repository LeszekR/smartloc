<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
function recordPosition($samochod_id, $c, $x, $y) {
    if ($x == '') $x = null;
    if ($y == '') $y = null;
    if ($x < -10 && $x > -20 || $y > 60 && $y < 80) {
        $x = null;
        $y = null;
    }
    $columns = "samochod_id, c, x, y";
    $params = "$1, $2, $3, $4";
    $values = array($samochod_id, $c, $x, $y);
    return sqlIndeksInsert('recordPosition', "smartloc.pozycja", $columns, $params, $values);
}

//------------------------------------------------------------------------------
function recordTextMsg($samochod_id, $od_kierowcy, $nadawca, $n_poz, $o_poz, $msg, $pic) {
    $columns = "samochod_id, od_kierowcy, nadawca, n_poz, o_poz, tresc, zdjecie";
    $params = '$1, $2, $3, $4, $5, $6, $7';
    $values = array($samochod_id, $od_kierowcy, $nadawca, $n_poz, $o_poz, $msg, $pic);
    sqlInsert('message', 'smartloc.wiadomosc', $columns, $params, $values);
}

//------------------------------------------------------------------------------

