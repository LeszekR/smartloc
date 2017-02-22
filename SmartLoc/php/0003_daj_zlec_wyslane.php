<?php

require '0000_baza_zapytania_gotowe.php';

//------------------------------------------------------------------------------
if (isset($_GET["wiadomosc_id"]) && !empty($_GET["wiadomosc_id"])) {
    $wiadomosc_id = sanitizeText($_GET['wiadomosc_id']);
    $ordSent = selOrderSent($wiadomosc_id);
    $ordSent = prepareOrderSent($ordSent);
}

//$data = json_encode($data);
$data = '{"zlecenie":"' . $ordSent . '"}';

sendHttp($data);

//------------------------------------------------------------------------------
function prepareOrderSent($ordSent) {
    $ordSent = str_replace('"', "'", $ordSent);
    return $ordSent;
}
