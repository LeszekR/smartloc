<?php

$ROOT = htmlspecialchars($_SERVER['DOCUMENT_ROOT']);
require $ROOT . '/php/sanitation.php';

session_start();
$_SESSION['grupa_id'] = 2;
$_SESSION['firma_id'] = 52522;
$_SESSION['imie'] = 'Piotr';
$_SESSION['nazwisko'] = 'Walczak';

require $ROOT . '/php/webpage/smartloc.php';

