<?php

require $ROOT . 'database\database_zapytania_proste.php';

//------------------------------------------------------------------------------
//polaczBaze();

BazaPg::Begin();
//sqlInsert('grupa', 'nazwa', "'Szybki Marian Kuratek'");
$daj = sqlSelect('','smartloc.grupa', '*', 'id > 1 AND id < 16');
////sqlUpdate('grupa', "nazwa='MUCHOMOR plamisty'", "id < 9 AND id >6");
//sqlDelete('grupa', "id > 32");
BazaPg::Commit();

ob_clean();
echo 'Wszystko ok.<br>';
echo var_dump($daj);

