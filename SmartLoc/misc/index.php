<?php
session_start();

//$ROOT = htmlspecialchars($_SERVER['DOCUMENT_ROOT']);
require __DIR__ . '/../sanitation.php';

$_SESSION['grupa_id'] = 2;
$_SESSION['firma_id'] = 52522;
$_SESSION['imie'] = 'Piotr';
$_SESSION['nazwisko'] = 'Walczak';

require __DIR__ . '/../webpage/smartloc.php';

