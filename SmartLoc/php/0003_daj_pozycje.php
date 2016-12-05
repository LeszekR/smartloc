<?php

$pozycje = '{"pozycje":""}';

if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {

    $plik = '../dane/json/0003_dane_poz_' . htmlspecialchars($_GET['zlecenie']) . '.json';

    if (file_exists($plik))
        $pozycje = file_get_contents($plik);
}

echo $pozycje;


