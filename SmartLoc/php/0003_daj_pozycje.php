<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {
    $zlecenie = sanitizeText($_GET['zlecenie']);
    $pozycje = dajPozycje($zlecenie);
}

$data = '{"pozycje":' . $pozycje . "}";

if ($_GET['previousDataHash'] !== md5($data)){
	echo $data;
}

//------------------------------------------------------------------------------
function dajPozycje($zlecenie) {

    $samochod_id = sqlSelect("public.sl_zlecenie", 
                            "samochod_id", 
                            "nr_zlec_naszego=$1", 
                             array($zlecenie));

    $okres = [];
    $okres = sqlSelect( "smartloc.zlecenie_monitorowane", 
                        "EXTRACT(epoch from start) AS start, EXTRACT(epoch from koniec) AS koniec", 
                        "nr_zlec_naszego=$1", 
                        array($zlecenie));

    if ($okres != false) {
        $start = $okres['start'];
        $koniec = $okres['koniec'];

        $pozycje = sqlSelect("smartloc.pozycja", 
                            "id,c AS t,x,y", 
                            "samochod_id = $1 AND c >= $2 AND c <= $3 "
                            . "ORDER BY t",
                            array($samochod_id, $start, $koniec)
                            );

if (rand()%3 == 0){
	$pozycje[] = $pozycje[0];
}
        
        $pozycje = json_encode($pozycje);
//        $pozycje = preg_replace( "/\"(\d+\.*\d*)\"/", '$1', $pozycje );
//        $pozycje = tworzJSON($pozycje);
        $pozycje = str_replace('null', '""', $pozycje);
//        $pozycje = str_replace('c:', 't:', $pozycje);
        return $pozycje;
    }
}
