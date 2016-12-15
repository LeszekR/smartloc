<?php

$adresy = '{"adresy":""}';

if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {

    $plik = '../dane/json/0002_dane_adr_' . htmlspecialchars($_GET['zlecenie']) . '.json';

    if (file_exists($plik))
        $adresy = file_get_contents($plik);
}

echo $adresy;
