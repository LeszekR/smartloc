<?php

require $ROOT . 'database\database_simple_requests.php';

//------------------------------------------------------------------------------
$data = sqlSelect('',"smartloc.grupa");
$data = json_encode($data);
$data = '{"grupy":' . $data . '}';
echo $data;

