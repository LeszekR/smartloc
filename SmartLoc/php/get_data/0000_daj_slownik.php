<?php

$ROOT = preg_replace('/\\\\php.*/', '', __DIR__) . '\\php\\';
require $ROOT . 'utils\0000_sanitacja.php';
require $ROOT . 'utils\dictionary.php';
dajSlownik(true);
