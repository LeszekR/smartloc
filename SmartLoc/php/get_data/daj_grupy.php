<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . '/php/database/database_simple_requests.php';

//------------------------------------------------------------------------------
$data = sqlSelect('',"smartloc.grupa");
$data = json_encode($data);
$data = '{"grupy":' . $data . '}';
echo $data;

