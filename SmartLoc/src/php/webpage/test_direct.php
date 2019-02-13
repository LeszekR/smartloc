<?php

require __DIR__ . '/../database/database_ready_functions.php';

$data = sqlSelect(null, 'smartloc.kolor_motyw', '*');

//$arr = array()

echo sendCleanBuffer(var_dump($data));
