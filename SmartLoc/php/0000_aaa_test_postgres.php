<?php

require '0000_baza_postgres.php';

//------------------------------------------------------------------------------
polaczBaze();
$daj = sqlSelect('grupa', '*', 'id > 2 AND id < 10');
//sqlInsert('grupa', 'nazwa', "'macio bąbelek'");
//    sqlUpdate('grupa', "nazwa='boróweczka miękka'", "id > 5 AND id < 9 AND id != 7");
//    sqlDelete('grupa', "id > 12 AND nazwa='15'");

ob_clean();
echo 'Wszystko ok.';
echo $daj;

