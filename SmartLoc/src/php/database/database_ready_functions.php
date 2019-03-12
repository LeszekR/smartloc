<?php

require __DIR__ . '/../database/database_simple_requests.php';

//==============================================================================
function getGlobalVar($variableName) {
    return sqlSelect(null, 'smartloc.zmienne_globalne', $variableName);
}

//------------------------------------------------------------------------------
function setCronSms($phone, $activateSms) {
    $sql = 'UPDATE smartloc.telefon_monitorowany 
            SET cron_sms = $1 
            WHERE telefon = $2';
    BazaPg::sqlZapytanie('setCronSms', $sql, array($activateSms, $phone));
}

// SELECT
//==============================================================================
function selLogIn($log_login) {
    return sqlSelect('selLogIn', 'smartloc.uzytkownik', 'imie, nazwisko, haslo, firma_id, grupa_id', "login=$1", array($log_login));
}

//------------------------------------------------------------------------------
function selEmail($log_login) {
    $sql = 'SELECT mail FROM smartloc.uzytkownik WHERE login=$1';
    return BazaPg::sqlZapytanie('selEmail', $sql, [$log_login]);
}

//------------------------------------------------------------------------------
function selFirebaseId($phone) {
    return sqlSelect('selFirebaseId', 'smartloc.telefon_monitorowany', 'firebase_id', "telefon = $1", array($phone));
}

//------------------------------------------------------------------------------
function selPhoneStatus($phone) {
    return sqlSelect('selPhoneStatus', 'smartloc.telefon_monitorowany', 'apk_aktywna', "telefon = $1", array($phone));
}

//------------------------------------------------------------------------------
function selPhonePassword($phone) {
    return sqlSelect('selPhonePassword', 'smartloc.telefon_monitorowany', 'haslo_http', 'telefon = $1', array($phone));
}

//------------------------------------------------------------------------------
function selPhoneLanguage($phone) {
    $sql = 'SELECT skrot FROM public.enm_jezyk
            WHERE id = 
                (SELECT jezyk
                FROM smartloc.telefon_monitorowany
                WHERE telefon=$1)';
    return BazaPg::sqlZapytanie('selPhoneLanguage', $sql, array($phone));
}

//------------------------------------------------------------------------------
function selTruckDriver($phone) {
    return sqlSelect('selTruckDriver', 'public.sl_kierowca', 'samochod_id, imie, nazwisko', 'telefon = $1', array($phone));
}

//------------------------------------------------------------------------------
function selTruckPhone($truckRegNo) {
    $sql = 'SELECT telefon FROM public.sl_kierowca WHERE samochod_id = '
            . '(SELECT samochod_id FROM public.sl_samochod WHERE sam_nr_rej = $1)';
    return BazaPg::sqlZapytanie('selTruckPhone', $sql, array($truckRegNo));
}

//------------------------------------------------------------------------------
function selTruckIdPhone($truckRegNo) {
    $sql = 'SELECT sl_samochod.samochod_id, telefon FROM public.sl_samochod
            LEFT JOIN public.sl_kierowca ON sl_samochod.samochod_id = sl_kierowca.samochod_id
            WHERE sl_samochod.sam_nr_rej=$1';
    return BazaPg::sqlZapytanie('selTruckIdPhone', $sql, array($truckRegNo));
}

//------------------------------------------------------------------------------
function selActivSmsTime($phone) {
    return sqlSelect('selActivSmsTime', 'smartloc.telefon_monitorowany', 'czas_ost_sms_aktyw', 'telefon = $1', array($phone));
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
function selTruckIdForOrder($ordNo) {
    return sqlSelect('selTruckIdForOrder', "public.sl_zlecenie", "samochod_id", "nr_zlec_naszego = $1", array($ordNo));
}

//------------------------------------------------------------------------------
function selTruckIdFromReg($regNo) {
    return sqlSelect('selTruckIdFromReg', "public.sl_samochod", "samochod_id", "sam_nr_rej = $1", array(regNo));
}

//------------------------------------------------------------------------------
function selMsgDataId($msgId) {
    return sqlSelect('selMsgDataId', "smartloc.wiadomosc", "samochod_id, od_kierowcy", "id = $1", array($msgId));
}

//------------------------------------------------------------------------------
function selOrdClosedCombo($combo, $selectByGuestId = '', $guestCompanyId = []) {
    $sql = 'SELECT DISTINCT ' . $combo
            . ' FROM public.sl_samochod_zlecenie'
            . ' WHERE '
            . '     NOT nr_zlec_naszego IS NULL '
            . '     AND ((NOT status IS NULL AND status = \'r\') OR zrealizowane = true)'
            . $selectByGuestId
            . '     AND NOT ' . $combo . ' IS NULL'
            . ' ORDER BY ' . $combo;
    return BazaPg::sqlZapytanie('selOrdClosedCombo' . $combo, $sql, $guestCompanyId, false);
}

//------------------------------------------------------------------------------
function selOrderSent($wiadomosc_id) {
    return sqlSelect('selOrderSent', 'smartloc.zlecenie_wyslane', 'tresc', 'wiadomosc_id=$1', array($wiadomosc_id));
}

//------------------------------------------------------------------------------
function selLastVersion($ordNo) {
    $sql = 'SELECT count(nr_zlec_naszego) 
            FROM smartloc.zlecenie_wyslane 
            WHERE nr_zlec_naszego = $1';
    return BazaPg::sqlZapytanie('selLastVersion', $sql, array($ordNo));
}

//------------------------------------------------------------------------------
function selTrpOrderData($ord) {
    $sql = 'SELECT 
                nr_zlec_naszego, 
                ladunek, 
                typ_nacz, 
                nr_referencyjny, 
                uwagi_spec
            FROM public.sl_zlecenie
            WHERE nr_zlec_naszego = $1';
    return BazaPg::sqlZapytanie('selTrpOrderData', $sql, array($ord));
}

//------------------------------------------------------------------------------
function selTrpAddrData($ord) {
    $sql = 'SELECT 
                zal_rozl, 
                kolejn, 
                przew_start, 
                przew_end, 
                nazwa_firmy_pelna AS nazwa_firmy, 
                miasto, 
                kod, 
                kod_2, 
                ulica, 
                nr_domu,
                nr_lokalu,
                x, y
            FROM public.sl_adres
            WHERE nr_zlec_naszego = $1
            ORDER BY przew_start, kolejn;';
    return BazaPg::sqlZapytanie('selTrpAddrData', $sql, array($ord), false);
}

//------------------------------------------------------------------------------
function selTrpFerryData($ord) {
    $sql = 'SELECT *
            FROM public.sl_prom_zlecenie
            WHERE nr_zlec_naszego = $1';
    return BazaPg::sqlZapytanie('selTrpFerryData', $sql, array($ord));
}

//------------------------------------------------------------------------------
function selOrdersAll() {
    $sql = 'SELECT 
                klient, 
                kli_zlec_nr,
                
                zal_kli_end_data,
                zal_kli_end_godz,
                zal_kod_poczt,
                zal_miasto,
                zal_liczba_miejsc,
                
                rozl_kli_end_data,
                rozl_kli_end_godz,
                rozl_kod_poczt,
                rozl_miasto,
                rozl_liczba_miejsc,
                
                kli_cena, 
                kli_wal,
                
                przewoznik,
                
                nr_zlec_naszego,
                status,
                sped_kli,
                sped_auto
                
            FROM public.sl_zlecenie;';

    return BazaPg::sqlZapytanie(null, $sql);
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

    return BazaPg::sqlZapytanie($prepStatName, $sql, array($phone), false);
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

    return BazaPg::sqlZapytanie('selMsgRecivTime', $sql, [$msgId, $samochod_id]);
}

//------------------------------------------------------------------------------
function selMsgData($id) {

    $sql = 'SELECT c AS czas_nad, nadawca, tresc, zdjecie 
            FROM 
                (SELECT nadawca, n_poz, tresc, zdjecie
                FROM smartloc.wiadomosc
                WHERE id = $1) w

            LEFT JOIN smartloc.pozycja
            ON pozycja.id = w.n_poz';

    return BazaPg::sqlZapytanie('selMsgData', $sql, array($id));
}

//------------------------------------------------------------------------------
function selPhonesAll() {
    $sql = 'SELECT telefon, cron_sms 
            FROM smartloc.telefon_monitorowany 
            ORDER BY telefon;';
    return BazaPg::sqlZapytanie(null, $sql);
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
function selLastMsgId($phone) {
    $sql = 'SELECT MAX(od_kierowcy) FROM smartloc.wiadomosc WHERE telefon = $1 LIMIT 1';
    return BazaPg::sqlZapytanie('selLastMsgId', $sql, array($phone));
}

//------------------------------------------------------------------------------
function selOrderDeadlines($ordNr) {
    // TODO ==> zmienić terminy dla pobierania wiadomości i pozycji na: od wysłania zlecenia do jego rozładunku
    // (obecnie są to granice miedzy załadunikiem a rozładunkiem    
//    $sql = 'EXTRACT(epoch from (klient_zal_data + COALESCE(klient_zal_godz,\'00:00\'))) AS start, 
//            EXTRACT(epoch from (klient_rozl_data + COALESCE(klient_rozl_godz,\'00:00\'))) AS koniec';
    // *************************************************************************
    // TODO usunąć po testach
    $sql = '0 AS start, 
            1700000000 AS koniec';
    // *************************************************************************
    return sqlSelect('selOrderDeadlines', 'public.sl_samochod_zlecenie', $sql, 'nr_zlec_naszego=$1', array($ordNr));
}

//------------------------------------------------------------------------------
function selOrderPositions($samochod_id, $start, $koniec) {
//    return sqlSelect('selOrderPositions','smartloc.pozycja', 'id, c AS t, x, y', 
//                    'samochod_id = $1 AND c >= $2 AND c <= $3 ORDER BY t',
//                    array($samochod_id, $start, $koniec)
//                    );
    $sql = 'SELECT id, c AS t, x, y
            FROM smartloc.pozycja
            WHERE samochod_id = $1 AND c >= $2 AND c <= $3 
            ORDER BY t;';
    return BazaPg::sqlZapytanie('selOrderPositions', $sql, array($samochod_id, $start, $koniec), false);
}

//------------------------------------------------------------------------------
function selOrderAddrs($zlecenie) {
    $sql = 'SELECT 
                id,
                zal_rozl,
                kolejn,
                zrealizowane AS status,
                klient_start AS t, 
                klient_end AS t_koniec,
                nazwa_firmy_pelna,
                miasto,
                kod,
                kod_2,
                ulica,
                nr_domu,
                nr_lokalu,
                x,y
            FROM public.sl_adres
            WHERE nr_zlec_naszego = $1
            ORDER BY zal_rozl DESC, kolejn ASC;';
    return BazaPg::sqlZapytanie('selOrderAddrs', $sql, array($zlecenie), false);
}

//------------------------------------------------------------------------------
function selMessages($samochod_id, $start, $koniec) {
    $sql = 'SELECT 
                wiadomosc.id AS id_wiad, 
                nadawca AS nadaw, 
                od_kierowcy AS od_kier, 
                n_poz, o_poz, c_poz, 
                tresc, 
                zdjecie AS plik, 
                c, 
                EXISTS (SELECT * FROM smartloc.zlecenie_wyslane 
                    WHERE wiadomosc_id = wiadomosc.id) AS zlec

            FROM 

                (SELECT * FROM smartloc.wiadomosc 
                WHERE 
                    samochod_id = $1
                    AND 
                    n_poz IN 
                        (SELECT id FROM smartloc.pozycja 
                        WHERE c >= $2 AND c <= $3) 
                ) wiadomosc

            LEFT JOIN 
                (SELECT id, c FROM smartloc.pozycja) poz 
                ON poz.id = n_poz 

            LEFT JOIN 
                (SELECT * FROM smartloc.zdjecie) zdj 
                ON wiadomosc.zdjecie = zdj.id 
                
            ORDER BY c';

    return BazaPg::sqlZapytanie('selMessages', $sql, array($samochod_id, $start, $koniec), false);
}

//------------------------------------------------------------------------------
function selColorThemes() {
    $sql = 'SELECT id, nazwa 
            FROM smartloc.kolor_motyw 
            ORDER BY nazwa';
    return BazaPg::sqlZapytanie(null, $sql);
}

//------------------------------------------------------------------------------
function selTheme($colorIdx) {
    $sql = 'SELECT * 
            FROM smartloc.kolor_motyw 
            WHERE id=$1';
    return BazaPg::sqlZapytanie('selTheme', $sql, array($colorIdx));
}

// EXISTS
//==============================================================================
function existsPosition($samochod_id, $c) {
    return sqlExists('existsPosition', 'smartloc.pozycja', 'samochod_id=$1 AND c=$2', array($samochod_id, $c));
}

// INSERT
//==============================================================================
function insOfficeMsgTime($samochod_id, $sendTime) {
    return insIdPosition($samochod_id, $sendTime, null, null);
}

//------------------------------------------------------------------------------
function insUser($imie, $nazwisko, $firma_id, $login, $hash, $mail, $grupa_id) {
    $kolumny = 'imie, nazwisko, firma_id, login, haslo, mail, grupa_id';
    $wartosci = array($imie, $nazwisko, $firma_id, $login, $hash, $mail, $grupa_id);
    return sqlInsert('', 'smartloc.uzytkownik', $kolumny, $wartosci);
}

// INSERT, RETURN ID
//==============================================================================
function insIdPosition($samochod_id, $c, $x, $y) {
    return BazaPg::sqlZapytanie(
                    'insIdPosition', "SELECT smartloc.zapisz_pozycje($1,$2,$3,$4)", array($samochod_id, $x, $y, $c));
}

//------------------------------------------------------------------------------
function insIdPic($picReceivedName) {
    return sqlIndeksInsert('insIdPic', 'smartloc.zdjecie', 'nazwa_oryg', array($picReceivedName));
}

//------------------------------------------------------------------------------
function insIdPhoneMsg($samochod_id, $phone, $od_kierowcy, $nadawca, $n_poz, $o_poz, $msg, $pic) {
    $columns = "samochod_id, telefon, od_kierowcy, nadawca, n_poz, o_poz, tresc, zdjecie";
    $values = array($samochod_id, $phone, $od_kierowcy, $nadawca, $n_poz, $o_poz, $msg, $pic);
    sqlInsert('message', 'smartloc.wiadomosc', $columns, $values);
}

//------------------------------------------------------------------------------
function insIdOfficeMsg($samochod_id, $phone, $msgId, $author, $n_poz, $msg, $pic) {
    $kolumny = "samochod_id, telefon, od_kierowcy, nadawca, n_poz, tresc, zdjecie";
    $wartosci = array($samochod_id, $phone, $msgId, $author, $n_poz, $msg, $pic);
    return sqlIndeksInsert("insIdNewMsg", "smartloc.wiadomosc", $kolumny, $wartosci);
}

//------------------------------------------------------------------------------
function insIdOrderSent($wiadomosc_id, $ordNo, $orderMsg) {
    $kolumny = "wiadomosc_id, nr_zlec_naszego, tresc";
    $wartosci = array($wiadomosc_id, $ordNo, $orderMsg);
    return sqlIndeksInsert('insIdOrderSent', "smartloc.zlecenie_wyslane", $kolumny, $wartosci);
}

//------------------------------------------------------------------------------
function insIdColorTheme($columnsStr, $themeArr) {
    return sqlIndeksInsert('insIdColorTheme', "smartloc.kolor_motyw", $columnsStr, $themeArr);
}

// UPDATE
//==============================================================================
function updViaSms($msgId) {
    sqlUpdate('updViaSms', 'smartloc.wiadomosc', 'sent_via_sms=$2', 'id=$1', array($msgId, true));
}

//------------------------------------------------------------------------------
function updPhoneStatus($status, $phone) {
    sqlUpdate('updPhoneStatus', 'smartloc.telefon_monitorowany', 'apk_aktywna=$1', "telefon = $2", array($status, $phone));
}

//------------------------------------------------------------------------------
function updFirebaseId($firebaseId, $phone) {
    sqlUpdate('updFirebaseId', 'smartloc.telefon_monitorowany', 'firebase_id=$1', 'telefon=$2', array($firebaseId, $phone));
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
function updPicName($picNewName, $picId) {
    sqlUpdate('updPicName', 'smartloc.zdjecie', 'plik = $1', 'id = $2', array($picNewName, $picId));
}

//------------------------------------------------------------------------------
function updRouteDuration($time, $ord) {
    sqlUpdate('updArrivTime', 'smartloc.zlecenie_monitorowane', 'czas_dojazdu=$1', 'nr_zlec_naszego=$2', array($time, $ord));
}

//------------------------------------------------------------------------------
function updActivSms($time, $phone) {
    sqlUpdate('updActivSms', 'smartloc.telefon_monitorowany', 'czas_ost_sms_aktyw=$1', 'telefon=$2', array($time, $phone));
}

//------------------------------------------------------------------------------
function updPhonePassword($hash, $phone) {
    sqlUpdate('updPhonePassword', 'smartloc.telefon_monitorowany', 'haslo_http=$1, czas_ost_sms_aktyw=null', 'telefon=$2', array($hash, $phone));
}

//------------------------------------------------------------------------------
function updLoginPass($superUserLogin, $login, $hash) {
    sqlUpdate('updLoginPass', 'smartloc.uzytkownik', 'login=$2, haslo=$3', 'login=$1', array($superUserLogin, $login, $hash));
}

//------------------------------------------------------------------------------
function updUserPass($login, $hash) {
    sqlUpdate('updUserPass', 'smartloc.uzytkownik', 'haslo=$2', 'login=$1', [$login, $hash]);
}

//------------------------------------------------------------------------------
function updAddrStatus($addrId, $status) {
    sqlUpdate('updAddrStatus', 'public.sl_adres', 'zrealizowane=$2', 'id=$1', [$addrId, $status]);
}

//------------------------------------------------------------------------------
function updOrdStatus($ordNo, $status) {
    sqlUpdate('updOrdStatus', 'public.sl_adres', 'zrealizowane=$2', 'nr_zlec_naszego=$1', [$ordNo, $status]);
}

//------------------------------------------------------------------------------
function updColorTheme($columnsStr, $themeArr) {
    sqlUpdate('updColorTheme', 'smartloc.kolor_motyw', $columnsStr, 'id=$1', $themeArr);
}

// DELETE
//==============================================================================
function delSmsOld() {
// TODO ==> UZUPEŁNIĆ: usunięcie z bazy sms na które zbyt długo nie przyszło potwierdzenie odbioru wszystkich części
// czas oczekiwania na odbiór może być np. 2 miesiące - te wiadomości albo zostały doręczone
// tylko nie dotarło potwierdzenie, albo nie zostały doręczone i już takie pozostaną
// obsłużyć też przypadek wielu firm korzystających z wielu baz SmartLoc
}

//------------------------------------------------------------------------------
function delColorTheme($id) {
    sqlDelete('delColorTheme', 'smartloc.kolor_motyw', 'id=$1', [$id]);
}
