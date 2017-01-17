<?php

require '0000_kompresja.php';

$okres_blokady_zadania_brakow_sms = 60 * 1000 * 10;

//------------------------------------------------------------------------------
function wyslijDoTelefonu($telefon, $wiadomosc) {

    // wyslanie PROWIZORKA DO TESTÓW - TU POTRZEBA ZREALIZOWAĆ PROTOKÓŁ
    // ... protokół (czekanie na potwierdzenie itd)...
    
    // wysłanie siecią - PUSH
    
    // wysłanie przez sms
}

//------------------------------------------------------------------------------
function wyslijDoKierowcy($telefon, $samochod_id, $wiadomosc_id, $nadawca = '', $tresc = '') {

    if ($telefon === null || $telefon === '') {
        BazaPg::Begin();
        $telefon = sqlSelect("public.sl_kierowca", "telefon", "samochod_id = $samochod_id");
        if ($tresc === '')
            $tresc = sqlSelect("smartloc.wiadomosc", "nadawca, tresc", "id=$wiadomosc_id");
        BazaPg::Commit();
    }
    
    // DOKOŃCZYĆ ....
//    $wiadomosc = sqlSelect('smartloc.wiadomosc', 'nadawca, ....... ppobrać czas n_poz', $warunki, $wartosci)
//
//    wyslijDoTelefonu($telefon, $wiadomosc);
}

//------------------------------------------------------------------------------
// wysłanie zaległych wiadomości
function sendPendingMsgs($telefon) {

    global $okres_blokady_zadania_brakow_sms;

    // sprawdzenie czy już upłynął wymagany czas od ostatniego wysłania zaległych wiadomości
    $czas_brakow_sms = sqlSelect("smartloc.kierowca_monitorowany", "EXTRACT (EPOCH FROM czas_brakow_sms) AS czas", "telefon = $1", array($telefon));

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

        $wiadomosci = BazaPg::sqlZapytanie(null, $sql);

        BazaPg::Commit();


        // wysłanie
        wyslijWiadomosciKierowcy($wiadomosci);

        // zapisanie nowego czasu ostatniego wysłania zaległych wiadomości do kierowcy
        //...==> WYKONAĆ PO TESTACH, bo będzie blokowało zrzut na parę minut - zakładam ok 10 min
    }
}

//------------------------------------------------------------------------------
function wyslijWiadomosciKierowcy($wiadomosci) {
    $wiad_wyslij = '';

    foreach ($wiadomosci as $w) {

        // kompresja czasu - odcięcie ostatnich 2 cyfr
        $czas = $w['czas_nad'];
        $czas = substr($czas, 0, strlen($czas) - 2);

        // string wiadomości
        $wiad_wyslij .= '^a' . $w['id'] . '*' . $czas . '*' . $w['nadawca'] . '*' . $w['tresc'];
    }
    $wiad_wyslij = substr($wiad_wyslij, 1);

    // kompresja stringu GZIP
    $wiad_wyslij = pack($wiad_wyslij);

    // wyslanie siecią - PROWIZORKA DO TESTÓW - TU POTRZEBA ZREALIZOWAĆ PROTOKÓŁ 
    echo $wiad_wyslij;
}

//------------------------------------------------------------------------------
function  sendRecivConfirm($recivConfirm) {
    
}
