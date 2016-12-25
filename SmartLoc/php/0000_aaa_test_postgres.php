<?php

require '0000_baza_postgres.php';

//------------------------------------------------------------------------------
//polaczBaze();

BazaPg::Begin();
//sqlInsert('grupa', 'nazwa', "'Szybki Marian Kuratek'");
$daj = sqlSelect('grupa', '*', 'id > 1 AND id < 16');
////sqlUpdate('grupa', "nazwa='MUCHOMOR plamisty'", "id < 9 AND id >6");
//sqlDelete('grupa', "id > 32");
BazaPg::Commit();

ob_clean();
echo 'Wszystko ok.<br>';
echo var_dump($daj);

