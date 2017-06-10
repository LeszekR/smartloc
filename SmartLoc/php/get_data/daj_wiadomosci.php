<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . '/php/database/database_simple_requests.php';

//------------------------------------------------------------------------------
$messages = "";

if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {
    $zlecenie = sanitizeText($_GET['zlecenie']);
    $messages = dajWiadomosci($zlecenie);
}

$data = '{"wiadomosci":' . $messages . "}";
sendHttp($data);

//------------------------------------------------------------------------------
function dajWiadomosci($zlecenie) {

    BazaPg::Begin();

    // czasy początku i końca zlecenia
    $czas_zlecenia = sqlSelect('',"smartloc.zlecenie_monitorowane", "start,koniec", "nr_zlec_naszego = $1", array($zlecenie));

    $start = strtotime($czas_zlecenia["start"]);
    $koniec = strtotime($czas_zlecenia["koniec"]);

    if ($start === false || $koniec === false) {
        return '';
    }
    
    // id samochodu
    $samochod_id = sqlSelect('',"public.sl_zlecenie", "samochod_id", "nr_zlec_naszego=$1", array($zlecenie));

    // wiadomości, których pozycje nadania mieszczą się w czasie trwania zlecenia
    $sql = "SELECT 
                wiadomosc.id AS id_wiad, 
                nadawca AS nadaw, 
                od_kierowcy AS od_kier, 
                n_poz, o_poz, c_poz, 
                tresc, 
                plik, 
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
                
            ORDER BY c";

    $wiadomosci = BazaPg::sqlZapytanie("", $sql, array($samochod_id, $start, $koniec));

    BazaPg::Commit();

    // przygotowanie JSON
    $wiadomosci = json_encode($wiadomosci);
    $wiadomosci = str_replace('null', '""', $wiadomosci);

    return $wiadomosci;
}
