<?php

/*<<<<<<< HEAD
require '0000_baza_postgres.php';
sqlTest();

$jezyk = null;

if (isset($_GET['jezyk']) && !empty($_GET['jezyk']))
    $jezyk = htmlspecialchars($_GET['jezyk']);

if ($jezyk == null && isset($_SERVER['HTTP_ACCEPT_LANGUAGE']) && !empty($_SERVER['HTTP_ACCEPT_LANGUAGE']))
    $jezyk = explode(',', htmlspecialchars($_SERVER['HTTP_ACCEPT_LANGUAGE']))[0];
    $jezyk = explode('-', $jezyk)[0];
	$jezyk = strtolower($jezyk);

if ($jezyk == null)
    $jezyk = 'pl';

if (strlen($jezyk) > 2)
    $jezyk = strlower(substr($jezyk, 0, 2));

ob_clean();
echo file_get_contents('../dane/json/0000_slownik_' . $jezyk . '.json');
=======*/
require  htmlspecialchars($_SERVER['DOCUMENT_ROOT']) . '/php/0003_daj_slownik.php';
dajSlownik(true);
//>>>>>>> 4eb5b7d9c02cf0e79f437e7c01641db851db6607
