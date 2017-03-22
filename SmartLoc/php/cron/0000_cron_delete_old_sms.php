<?php

$ROOT = preg_replace('/\\\\php.*/', '', __DIR__) . '\\php\\';
require $ROOT . 'database\database_zapytania_gotowe.php';
delSmsOld();

