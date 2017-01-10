<?php

$okres_blokady_zadania_brakow_sms = 10 * 60;

// uwaga - znaki zakazane w treści wiadomości: ^  *
// są potrzebne do dzielenia treści wiadomości na elementy
//------------------------------------------------------------------------------
if (isset($_POST['w']) && !empty($_POST['w'])) {

    $w = htmlspecialchars($_POST['w']);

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

//------------------------------------------------------------------------------
// wysłanie zaległych wiadomości
function wyslijZalegleWiad($telefon) {

    // sprawdzenie czy już upłynął wymagany czas od ostatniego wysłania zaległych wiadomości
    $czas_brakow_sms = sglSelect("smartloc.kierowca_monitorowany", "czas_brakow_sms", "telefon = $1", array($telefon));

    if (time() > $czas_brakow_sms + $okres_blokady_zadania_brakow_sms) {

    
        BazaPg::Begin();

        // pobranie zaległych wiadomości
        $samochod_id = sqlSelect("public.sl_kierowca", "samochod_id", "telefon = $1", array($telefon));

        $sql = "SELECT w.id, nadawca, tresc, c AS czas_nad
                    FROM 
                        (SELECT id, samochod_id, nadawca, n_poz, tresc
                        FROM smartloc.wiadomosc
                            WHERE 
                            samochod_id = $samochod_id
                            AND do_kierowcy = 1
                            AND o_poz IS NULL AND c_poz IS NULL) w

                    LEFT JOIN smartloc.pozycja
                    ON pozycja.id = w.n_poz";

        $wiadomosci = BazaPg::sqlZapytanie('', $sql);

        BazaPg::Commit();


        // ==> KOMPRESJA
        require '0000_kompresja.php';
        $wiadomosci = kompresja($wiadomosci);


        // wysłanie 
        echo $wiadomosci;
    }
}
