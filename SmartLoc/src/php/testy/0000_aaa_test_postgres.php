<?php

require $ROOT . './src/php/database/database_simple_requests.php';

//------------------------------------------------------------------------------
//polaczBaze();

BazaPg::Begin();
//sqlInsert('grupa', 'nazwa', "'Szybki Marian Kuratek'");
$daj = sqlSelect('','smartloc.grupa', '*', 'id > 1 AND id < 16');
////sqlUpdate('grupa', "nazwa='MUCHOMOR plamisty'", "id < 9 AND id >6");
//sqlDelete('grupa', "id > 32");
BazaPg::Commit();

if (ob_get_contents()) ob_end_clean();
echo 'Wszystko ok.<br>';
echo var_dump($daj);

