<?php

require $ROOT . 'database/database_zapytania_proste.php';

//------------------------------------------------------------------------------
$data = sqlSelect('',"smartloc.grupa");
$data = json_encode($data);
$data = '{"grupy":' . $data . '}';
echo $data;

