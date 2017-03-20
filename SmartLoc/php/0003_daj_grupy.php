<?php

require 'baza_danych/0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
$data = sqlSelect('',"smartloc.grupa");
$data = json_encode($data);
$data = '{"grupy":' . $data . '}';
echo $data;

