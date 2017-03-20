<?php

//------------------------------------------------------------------------------
function dajJezyk() {

    $jezyk = null;

    if (isset($_GET['jezyk']) && !empty($_GET['jezyk'])) {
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

    // Wyłączyć wszzystko co nie należy do zapisanych słowników

    if ($jezyk == null)
        $jezyk = 'pl';

    if (strlen($jezyk) > 2)
        $jezyk = strtolower(substr($jezyk, 0, 2));

    return $jezyk;
}

//------------------------------------------------------------------------------
function dajSlownik($czyJson, $jezyk = null) {

    if ($jezyk === null) {
        $jezyk = dajJezyk();
    }

    $adres = htmlspecialchars($_SERVER['DOCUMENT_ROOT']);
    $plik = file_get_contents($adres . '/dane/slowniki/0000_slownik_' . $jezyk . '.txt');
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
    } else {
        return $slownik;
    }
}
