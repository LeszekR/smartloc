<?php

require './baza_danych/0000_baza_zapytania_gotowe.php';


//------------------------------------------------------------------------------
$data = selOrdersAll();

$data = json_encode($data);
$data = str_replace('null', '""', $data);
$data = '{"zlecenia":' . $data . '}';

sendHttp($data);

