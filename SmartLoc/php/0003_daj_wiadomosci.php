<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {
    $zlecenie = htmlspecialchars($_GET['zlecenie']);
    $wiadomosci = dajWiadomosci($zlecenie);
}
echo '{"wiadomosci":' . $wiadomosci . "}";

//------------------------------------------------------------------------------
function dajWiadomosci($zlecenie) {

    BazaPg::Begin();

    // czasy początku i końca zlecenia
    $czas_zlecenia = sqlSelect("smartloc.zlecenie_monitorowane", "start,koniec", "nr_zlec_naszego = $zlecenie");
    $start = strtotime($czas_zlecenia["start"]);
    $koniec = strtotime($czas_zlecenia["koniec"]);

    // id samochodu
    $samochod_id = sqlSelect("public.sl_zlecenie", "samochod_id", "nr_zlec_naszego = $zlecenie");

    // wiadomości, których pozycje nadania mieszczą się w czasie trwania zlecenia
    $sql = "SELECT 
                wiadomosc.id AS id_wiad, 
                nadawca AS nadaw, 
                do_kierowcy AS do_kier, 
                n_poz, o_poz, c_poz, 
                tresc, 
                zdjecie AS plik, 
                c 

            FROM 

                (SELECT * FROM smartloc.wiadomosc 
                WHERE 
                    samochod_id = $samochod_id
                    AND 
                    n_poz IN 
                        (SELECT id FROM smartloc.pozycja 
                        WHERE c >= $start AND c <= $koniec) 
                ) wiadomosc

            LEFT JOIN 
                (SELECT id, c FROM smartloc.pozycja) poz 
                ON poz.id = n_poz 

            ORDER BY c";

    $wiadomosci = BazaPg::sqlZapytanie($sql, true);

    BazaPg::Commit();


    // przygotowanie JSON
    $wiadomosci = json_encode($wiadomosci);
    $wiadomosci = str_replace('null', '""', $wiadomosci);

    return $wiadomosci;
}
