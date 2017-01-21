<?php

$adr = htmlspecialchars($_SERVER['DOCUMENT_ROOT']);
require $adr . '/php/0000_sanitacja.php';

session_start();
$_SESSION['grupa_id'] = 2;
$_SESSION['firma_id'] = 52522;
$_SESSION['imie'] = 'Piotr';
$_SESSION['nazwisko'] = 'Walczak';

require $adr . '/php/smartloc.php';

