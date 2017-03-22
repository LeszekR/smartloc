<?php

//------------------------------------------------------------------------------
function dajJezyk() {

    $jezyk = null;

    if (isset($_GET['jezyk']) && !empty($_GET['jezyk'])) {
        $jezyk = sanitizeText($_GET['jezyk']);
    }
    else if (isset($_POST['jezyk']) && !empty($_POST['jezyk'])) {
        $jezyk = sanitizeText($_GET['jezyk']);
    }

    if ($jezyk == null && isset($_COOKIE['jezyk'])) {
        $jezyk = sanitizeText($_COOKIE['jezyk']);
    }

    if ($jezyk == null && isset($_SERVER['HTTP_ACCEPT_LANGUAGE']) && !empty($_SERVER['HTTP_ACCEPT_LANGUAGE'])) {
        $jezyk = explode(',', sanitizeText($_SERVER['HTTP_ACCEPT_LANGUAGE']))[0];
        $jezyk = explode('-', $jezyk)[0];
        $jezyk = strtolower($jezyk);
    }

    // domyślny język - polski
    if ($jezyk == null)
        $jezyk = 'pl';

    if (strlen($jezyk) > 2)
        $jezyk = strtolower(substr($jezyk, 0, 2));

    
    // zamiana wszystkich języków których nie ma w słownikach programu na angielski
    $slowniki = 'pl,en';
    if (strpos($slowniki, $jezyk) === false)
        $jezyk = 'en';

    return $jezyk;
}

//------------------------------------------------------------------------------
function dajSlownik($czyJson, $jezyk = null) {

    if ($jezyk === null) {
        $jezyk = dajJezyk();
    }

//    $adres = htmlspecialchars($_SERVER['DOCUMENT_ROOT']);
    $adres = preg_replace('/\\\\SmartLoc\\\\.*/', '\\SmartLoc\\', __DIR__);
    $plik = file_get_contents($adres . '/slowniki/0000_slownik_' . $jezyk . '.txt');
    $plik = preg_split("/\\r\\n|\\r|\\n/", $plik);
    $slownik = [];

    foreach ($plik as $pozycja) {
        $tx = explode('::', $pozycja);
        $slownik[$tx[0]] = $tx[1];
    }

    if ($czyJson) {
        ob_clean();
        setcookie('jezyk', $jezyk, -1, "/");
        echo json_encode($slownik);
    }
    else {
        return $slownik;
    }
}
