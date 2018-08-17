<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . './src/php/utils/sanitation.php';
require $ROOT . './src/php/utils/dictionary.php';
dajSlownik(true);
