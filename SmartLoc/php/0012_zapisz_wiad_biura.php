<?php

require '0000_baza_zapytania_proste.php';
require '0014_zapisz_zdjecia.php';

if (isset($_POST['samochody']) && !empty($_POST['samochody'])) {

    $samochody = sanitizeText($_POST['samochody']);
    $tekst = sanitizeText($_POST['tekst']);

    zapiszWiadBiura($samochody, $tekst);
}

//------------------------------------------------------------------------------
function zapiszWiadBiura($samochody, $tekst) {

    $czas = time();

    session_start();
    $nadawca = $_SESSION['imie'] . ' ' . $_SESSION['nazwisko'];
    $sam = explode(",", $samochody);

    // pobranie ewentualnych plików przesłanych z wiadomością
    $zdjecia = [];
    if (isset($_FILES) && !empty($_FILES)) {
        $zdjecia = recordPixHttp($sam[0]);
    }

    // zapisanie wiadomości na serwerze
    $samoch_wiadom = [];
    $i = 0;

    $zdj = null;
    if (count($zdjecia) > 0)
        $zdj = $zdjecia[0];


    foreach ($sam as $samochod) {

        BazaPg::Begin();
        $samochod_id = sqlSelect("public.sl_samochod", "samochod_id", "sam_nr_rej = $1", array($samochod));

        if ($samochod_id === null) {
            echo "Nie znaleziono w bazie id samochodu dla nr rejestr.: $samochod";
            logError(" - nowa pozycja. Nie znaleziono w bazie id samochodu dla nr rejestr.: $samochod");
        }
        else {
            $samoch_wiadom[$i][0] = $samochod_id;

            $kolumny = "samochod_id, c";
            $parametry = "$1, $2";
            $wartosci = array($samochod_id, $czas);
            $n_poz = sqlIndeksInsert("czasWiadBiura", "smartloc.pozycja", $kolumny, $parametry, $wartosci);

            $kolumny = "samochod_id, do_kierowcy, nadawca, n_poz, tresc, zdjecie";
            $parametry = "$1, $2, $3, $4, $5, $6";
            $wartosci = array($samochod_id, 1, "$nadawca", $n_poz, "$tekst", $zdj);
            $wiadomosc_id = sqlIndeksInsert("wiadomoscBiuraN", "smartloc.wiadomosc", $kolumny, $parametry, $wartosci);

            $samoch_wiadom[$i][1] = $wiadomosc_id;

            $i++;
        }

        BazaPg::Commit();
    }

    // wysłanie wiadomości do kierowców
    if ($i > 0) {
        require '0021_wyslij_wiad_kier.php';

        foreach ($samoch_wiadom as $sw) {
//            sendMsgToDriver(null, (int) $sw[0], (int) $sw[1], $nadawca, $tekst);
        }
    }
}
