<?php

require '0000_baza_zapytania_proste.php';

if (isset($_POST['samochody']) && !empty($_POST['samochody'])) {

    $samochody = oczyscTekst($_POST['samochody']);
    $tekst = oczyscTekst($_POST['tekst']);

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
        $folder_zdjec = '../dane/zdjecia';

        foreach ($_FILES as $klucz => $wart) {
            if ($_FILES[$klucz]['error'] == UPLOAD_ERR_OK) {

                $nazwa_tmp = $_FILES[$klucz]['tmp_name'];
                $nazwa_oryg = $_FILES[$klucz]['name'];
                $mime = preg_replace("/.*\./", '', $nazwa_oryg);

                // DODAĆ - czyszczenie z niebezpiecznych znaków nazwy zdjęcia
                // użyć file API - js podzielić blob na małe - do zaliczenia
                // poczytać o cross-site scripting - zabezpieczyć też stosowanie wysokich znaków z unicode, itd.
                $rozmiar = $_FILES[$klucz]['size'];

                if ($rozmiar < 2000000 && preg_match('/[(jpg)(png)(tiff)]/', $mime) === 1) {

//                    $nazwa_oryg = oczyscPlik($nazwa_oryg);
                    $zdjecie_id = sqlIndeksInsert("nowe_zdjecie_n", 'smartloc.zdjecie', 'nazwa_oryg', '$1', array($nazwa_oryg));
                    array_push($zdjecia, $zdjecie_id);

                    $zdjecie_id = str_pad($zdjecie_id, 4, '0', STR_PAD_LEFT);
                    $zdjecie = $sam[0] . '_' . $zdjecie_id . '.' . $mime;

                    sqlUpdate('nazwaZdjecia', 'smartloc.zdjecie', 'plik = $1', 'id = $2', array($zdjecie, $zdjecie_id));
                    move_uploaded_file($nazwa_tmp, "$folder_zdjec/$zdjecie");
                }
            }
        }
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
            zapiszBlad(" - nowa pozycja. Nie znaleziono w bazie id samochodu dla nr rejestr.: $samochod");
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
            wyslijDoKierowcy(null, (int) $sw[0], (int) $sw[1], $nadawca, $tekst);
        }
    }
}
