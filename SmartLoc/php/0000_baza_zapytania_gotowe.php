<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
function getGlobalVar($variableName) {
    return sqlSelect(null, 'smartloc.zmienne_globalne', $variableName);
}

////------------------------------------------------------------------------------
//function updCronNetCounter($phone, $counter) {
//    sqlUpdate('updCronNetCounter', 'smartloc.kierowca_monitorowany', 'cron_net_counter=$2', 'telefon=$1', array($phone, $counter));
//}
//------------------------------------------------------------------------------
function setCronSms($phone, $activateSms) {
    $sql = 'UPDATE smartloc.kierowca_monitorowany 
            SET cron_sms = $1 
            WHERE telefon = $2';
    BazaPg::sqlZapytanie('setCronSms', $sql, array($activateSms, $phone));
}

//------------------------------------------------------------------------------
function updViaSms($msgId) {
    sqlUpdate('updViaSms', 'smartloc.wiadomosc', 'sent_via_sms=$2', 'id=$1', array($msgId, true));
}

//------------------------------------------------------------------------------
function selFirebaseId($phone) {
    return sqlSelect('selFirebaseId', 'smartloc.kierowca_monitorowany', 'firebase_id', "telefon = $1", array($phone));
}

//------------------------------------------------------------------------------
function updPhoneStatus($status, $phone) {
    return sqlUpdate('updPhoneStatus', 'smartloc.kierowca_monitorowany', 'apk_aktywna', "telefon = $2", array($status, $phone));
}

//------------------------------------------------------------------------------
function selPhoneStatus($phone) {
    return sqlSelect('selPhoneStatus', 'smartloc.kierowca_monitorowany', 'apk_aktywna', "telefon = $1", array($phone));
}

//------------------------------------------------------------------------------
function selTruckDriver($phone) {
    return sqlSelect('selTruckDriver', 'public.sl_kierowca', 'samochod_id, imie, nazwisko', 'telefon = $1', array($phone));
}

//------------------------------------------------------------------------------
function selRegNo($samochod_id) {
    return sqlSelect('selRegNo', 'public.sl_samochod', 'sam_nr_rej', 'samochod_id = $1', array($samochod_id));
}

//------------------------------------------------------------------------------
function selPhone($samochod_id) {
    return sqlSelect('selPhone', "public.sl_kierowca", "telefon", "samochod_id = $1", array($samochod_id));
}

//------------------------------------------------------------------------------
function selOrderNo($regNo) {
    return sqlSelect('selOrderNo', 'public.sl_samochod_zlecenie', 'nr_zlec_naszego', 'sam_nr_rej = $1', array($regNo));
}

//------------------------------------------------------------------------------
function updMsgPositionO($position, $msgId) {
    sqlUpdate('updMsgPositionO', 'smartloc.wiadomosc', 'o_poz=$1', 'id=$2', array($position, $msgId));
}

//------------------------------------------------------------------------------
function updMsgPositionC($position, $msgId) {
    sqlUpdate('updMsgPositionC', 'smartloc.wiadomosc', 'c_poz=$1', 'id=$2', array($position, $msgId));
}

//------------------------------------------------------------------------------
function insIdPic($picReceivedName) {
    return sqlIndeksInsert('insIdPic', 'smartloc.zdjecie', 'nazwa_oryg', '$1', array($picReceivedName));
}

//------------------------------------------------------------------------------
function updPicName($picNewName, $picId) {
    sqlUpdate('updPicName', 'smartloc.zdjecie', 'plik = $1', 'id = $2', array($picNewName, $picId));
}

//------------------------------------------------------------------------------
function selPendingMsgs($phone, $time = null) {

    // $cronWaitWithSms : 
    // - time in seconds
    // - which cron should wait for reception confirmation after push
    // - before it sends sms if the confirmation is still not in db


    $wait = '';
    $noSms = '';
    $prepStatName = 'selPendingMsgs';
    $params = array($phone);

    if ($time !== null) {
        $wait = ', (c > $2) AS czekaj ';
        $noSms = ' AND sent_via_sms = FALSE';
        $prepStatName = 'selPendingMsgsBeforeSms';
        array_push($params, $time);
    }

    $sql = 'SELECT w.id, nadawca, tresc, c AS czas_nad, zdjecie ' . $wait . '
            FROM 

            (SELECT id, samochod_id, nadawca, n_poz, tresc, zdjecie
            FROM smartloc.wiadomosc
            WHERE 
                samochod_id = 
                    (SELECT samochod_id 
                    FROM public.sl_kierowca 
                    WHERE telefon = $1) 
                AND od_kierowcy = 0
                AND o_poz IS NULL AND c_poz IS NULL' . $noSms . '
            ) w

            LEFT JOIN smartloc.pozycja
            ON pozycja.id = w.n_poz ';

    return BazaPg::sqlZapytanie($prepStatName, $sql, $params, false);
}

//------------------------------------------------------------------------------
function selSmsGaps($phone, $cronWaitWithSms = null) {


    // ==> UZUPEŁNIĆ dla obsłużenia wiadomości dzielonych dla sms-ów
//    $sql = 'SELECT ...
//                FROM ...
//                ...';
//    return BazaPg::sqlZapytanie(null, $sql);
    // ==> USUNĄĆ po uzupełnieniu obsługi dzielonych sms
    return false;
}

//------------------------------------------------------------------------------
function selMsgRecivTime($msgId, $samochod_id) {

    $sql = 'SELECT c AS recTime 
            FROM smartloc.pozycja 
            WHERE id = 
                (SELECT o_poz 
                 FROM smartloc.wiadomosc
                 WHERE od_kierowcy = $1 AND samochod_id = $2);';

    return BazaPg::sqlZapytanie('selMsgRecivTime', $sql, array($msgId, $samochod_id));
}

//------------------------------------------------------------------------------
function selMsgData($id) {

    $sql = "SELECT c AS czas_nad, nadawca, tresc, zdjecie 
            FROM 
                (SELECT nadawca, n_poz, tresc, zdjecie
                FROM smartloc.wiadomosc
                WHERE id = $1) w

            LEFT JOIN smartloc.pozycja
            ON pozycja.id = w.n_poz";

    return BazaPg::sqlZapytanie('selMsgData', $sql, array($id));
}

//------------------------------------------------------------------------------
function selPhonesAll() {

    $sql = 'SELECT telefon, cron_sms 
            FROM smartloc.kierowca_monitorowany 
            ORDER BY telefon;';

    return BazaPg::sqlZapytanie(null, $sql);
}

//------------------------------------------------------------------------------
function delSmsOld() {
    // ==> UZUPEŁNIĆ: usunięcie z bazy sms na które zbyt długo nie przyszło potwierdzenie odbioru wszystkich części
    // czas oczekiwania na odbiór może być np. 2 miesiące - te wiadomości albo zostały doręczone
    // tylko nie dotarło potwierdzenie, albo nie zostały doręczone i już takie pozostaną
    // obsłużyć też przypadek wielu firm korzystających z wielu baz SmartLoc
}

//------------------------------------------------------------------------------
function selTruckOrders($samochod_id) {
    $sql = 'SELECT nr_zlec_naszego
            FROM public.sl_zlecenie
            WHERE samochod_id = $1';
    return BazaPg::sqlZapytanie('ordersOfTruck', $sql, array($samochod_id), false);
}

//------------------------------------------------------------------------------
function selLastPosition($samochod_id) {
    $sql = 'SELECT ost_poz_x AS lng, ost_poz_y AS lat, ost_poz_c
            FROM public.sl_samochod_zlecenie
            WHERE sam_nr_rej = 
                    (SELECT sam_nr_rej 
                    FROM public.sl_samochod
                    WHERE samochod_id = $1)
            LIMIT 1';
    return BazaPg::sqlZapytanie('lastPosition', $sql, array($samochod_id));
}

//------------------------------------------------------------------------------
function selNextStop($ord) {
    $sql = 'SELECT x AS lng, y AS lat, przew_start, kolejn
            FROM public.sl_adres
            WHERE	
                zrealizowane = FALSE	
                AND nr_zlec_naszego = $1
            ORDER BY przew_start, kolejn
            LIMIT 1;';
    return BazaPg::sqlZapytanie('nextStop', $sql, array($ord));
}

//------------------------------------------------------------------------------
function updRouteDuration($time, $ord) {
    sqlUpdate('updArrivTime', 'smartloc.zlecenie_monitorowane', 'czas_dojazdu=$1', 'nr_zlec_naszego=$2', array($time, $ord));
}

//------------------------------------------------------------------------------
function selMsgDataId($msgId) {
    return sqlSelect('', "smartloc.wiadomosc", "samochod_id, od_kierowcy", "id = $1", array($msgId));
}

//------------------------------------------------------------------------------
function insMsgOfficeReadTime($samochod_id, $sendTime) {
    $kolumny = "samochod_id, c";
    $parametry = "$1, $2";
    $wartosci = array($samochod_id, $sendTime);
    return sqlIndeksInsert('insMsgReadTime', 'smartloc.pozycja', $kolumny, $parametry, $wartosci);
}
