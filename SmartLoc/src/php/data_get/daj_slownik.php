<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . './php/utils/sanitation.php';
require $ROOT . './php/utils/dictionary.php';
dajSlownik(true);
