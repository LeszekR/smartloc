<?php

//$adr = htmlspecialchars($_SERVER['DOCUMENT_ROOT']);
$ROOT = preg_replace('/\\\\php.*/', '', __DIR__) . '\\php\\';

require $ROOT . 'utils\sanitation.php';
require $ROOT . 'log_in\log_in_window.php';
