<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
$dane = sqlSelect("smartloc.grupa");
$dane = json_encode($dane);
$dane = '{"grupy":' . $dane . '}';
echo $dane;

