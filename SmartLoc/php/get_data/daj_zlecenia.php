<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . '/php/database/database_ready_functions.php';


//------------------------------------------------------------------------------
$data = selOrdersAll();

$data = json_encode($data);
$data = str_replace('null', '""', $data);
$data = '{"zlecenia":' . $data . '}';

sendHttp($data);

