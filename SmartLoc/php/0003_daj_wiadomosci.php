<?php

$wiadomosci = '{"wiadomosci":""}';

if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {

    $plik = '../dane/json/0002_dane_wiad_' . htmlspecialchars($_GET['zlecenie']) . '.json';

    if (file_exists($plik))
        $wiadomosci = file_get_contents($plik);
}

echo $wiadomosci;


