<?php

$ROOT = preg_replace('/\\\\php.*/', '', __DIR__) . '\\php\\';
require $ROOT . 'utils\sanitation.php';
require $ROOT . 'utils\dictionary.php';
dajSlownik(true);
