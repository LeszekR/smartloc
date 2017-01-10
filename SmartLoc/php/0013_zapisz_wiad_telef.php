<?php

require '0021_wyslij_wiad_kier.php';

// UWAGA - znaki zakazane w treści wiadomości: ^  *   
// te znaki są potrzebne do dzielenia treści wiadomości na elementy
// znak ^ oddziela kolejne elementy serii (kolejne pozycje, kolejne wiadomości itd)
// znak * oddziela składniki jednego elementu (np. czas, x, y, treść wiadomości)
// 
//------------------------------------------------------------------------------
if (isset($_POST['w']) && !empty($_POST['w'])) {

    $w = htmlspecialchars($_POST['w']);

    $wiadomosci = deKompresja($w);


    $wiadomosci = explode("^", $w);

    $telefon = $wiadomosci[0];

    $wiadomosci = array_slice($wiadomosci, 1);

    foreach ($wiadomosci as $wiad) {

        require '0011_zapisz_pozycje.php';


        $typ = substr($wiad, 0, 1);
        $wiad = substr($wiad, 1);
        $el = explode('*', $wiad);

        switch ($typ) {

            case "p":
                zapiszPozycje($telefon, (float) $el[1], (float) $el[2], (int) $el[0]);
                break;

            case "w":
                zapiszWiadomoscTel($telefon, $el[0], $el[1], $el[2], $el[3]);
                break;

            case "i":
                zapiszPotwierdzTel($telefon, $el[0], $el[1], $el[2], $el[3]);
                break;

            case "z":
                $zdj = htmlspecialchars($_POST['z']);
                zapiszZdjecie($telefon, $el[0], $el[1], $el[2], $el[3], $zdj);
                break;
        }
    }

    wyslijZalegleWiad($telefon);
}
