<?php

require $ROOT . 'database/database_zapytania_gotowe.php';


//------------------------------------------------------------------------------
$data = selOrdersAll();

$data = json_encode($data);
$data = str_replace('null', '""', $data);
$data = '{"zlecenia":' . $data . '}';

sendHttp($data);

