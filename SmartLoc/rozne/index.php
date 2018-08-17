<?php
session_start();

$ROOT = htmlspecialchars($_SERVER['DOCUMENT_ROOT']);
require $ROOT . './src/php/sanitation.php';

$_SESSION['grupa_id'] = 2;
$_SESSION['firma_id'] = 52522;
$_SESSION['imie'] = 'Piotr';
$_SESSION['nazwisko'] = 'Walczak';

require $ROOT . './src/php/webpage/smartloc.php';

