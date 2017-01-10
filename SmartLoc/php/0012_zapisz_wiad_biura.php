<?php

if (isset($_POST['r']) && !empty($_POST['r'])) {

    $sam_nr_rej = htmlspecialchars($_POST['r']);
    $tresc = htmlspecialchars($_POST['w']);

    zapiszWiadBiura($sam_nr_rej, $tresc);
}

//------------------------------------------------------------------------------
function zapiszWiadBiura($sam_nr_rej, $tresc) {

    require '0000_baza_zapytania_proste.php';

    // ==> UZUPEŁNIĆ: pobranie autora wiadomości = zalogowany użytkownik w tej sesji
    if (rand(1, 10) > 5)
        $nadawca = 'Stefan Trąba';
    else
        $nadawca = 'Zuzanna Kicia';
    // **********************************************************


    // zapisanie wiadomości na serwerze
    $czas = time();
    
    $sam = explode(",", $sam_nr_rej);
    $sw = [];
    $i = 0;

    foreach ($sam as $samochod) {

        BazaPg::Begin();
        $samochod_id = sqlSelect("public.sl_samochod", "samochod_id", "sam_nr_rej = $1", array($samochod));

        if ($samochod_id === null) {
            echo "Nie znaleziono w bazie id samochodu dla nr rejestr.: $samochod";
            zapiszBlad(" - nowa pozycja. Nie znaleziono w bazie id samochodu dla nr rejestr.: $samochod");
        } 
        else {
            $sw[$i][0] = $samochod_id;
            
            $kolumny = "samochod_id, c";
            $parametry = "$1, $2";
            $wartosci = "$samochod_id, $czas";
            $n_poz = sqlIndeksInsert("zapiszPozycjeBiura", "pozycja", $kolumny, $parametry, $wartosci);
        
            $kolumny = "samochod_id, do_kierowcy, nadawca, n_poz, tresc";
            $wartosci = "$samochod_id, 1, '$nadawca', $n_poz, '$tresc'";
            $wiadomosc_id = sqlIndeksInsert("wiadomosc", $kolumny, $wartosci);

            $sw[$i][1] = $wiadomosc_id;
            
            $i++;
        }

        BazaPg::Commit();
    }

    // wysłanie wiadomości do kierowców
    if ($i > 0) {
        require '0021_wyslij_wiad_kier.php';

        foreach ($sw as $samochod_wiadomosc) {
            wyslijWiadKierowcy($samochod_wiadomosc, $tresc);
        }
    }
}
