<?php


// ==> ZASTĄPIĆ pobraniem tej zmiennej z bazy danych
/* prowizorka */ $okres_blokady_zadania_brakow_sms = 60 * 1000 * 10;

//------------------------------------------------------------------------------
// pobranie zaległych wiadomości
function getPendingMsgs($phone) {

    global $okres_blokady_zadania_brakow_sms;

    // sprawdzenie czy już upłynął wymagany czas od ostatniego wysłania zaległych wiadomości
    $czas_brakow_sms = sqlSelect('',"smartloc.kierowca_monitorowany", "EXTRACT (EPOCH FROM czas_brakow_sms) AS czas", "telefon = $1", array($phone));

    if (time() > $czas_brakow_sms + $okres_blokady_zadania_brakow_sms) {


        BazaPg::Begin();

        // pobranie zaległych wiadomości
        $samochod_id = sqlSelect('',"public.sl_kierowca", "samochod_id", "telefon = $1", array($phone));

        $sql = "SELECT w.id, nadawca, tresc, c AS czas_nad
                FROM 
                    (SELECT id, samochod_id, nadawca, n_poz, tresc
                    FROM smartloc.wiadomosc
                    WHERE 
                        samochod_id = $samochod_id
                        AND od_kierowcy = 0
                        AND o_poz IS NULL AND c_poz IS NULL) w

                LEFT JOIN smartloc.pozycja
                ON pozycja.id = w.n_poz";

        $messages = BazaPg::sqlZapytanie(null, $sql);

        BazaPg::Commit();


        return $messages;
    }
}
