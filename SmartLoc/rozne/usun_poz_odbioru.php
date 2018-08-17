<?php


if (isset($_POST['samochod_id'])) {
    usunPozOdbioru($_POST['samochod_id']);
}

//------------------------------------------------------------------------------
// ==> USUNĄĆ - funkcja tylko do testów
function usunPozOdbioru($samochod_id) {

    require $ROOT . './src/php/database/database_engine.php';

    $sql = 'UPDATE smartloc.wiadomosc 
            SET o_poz = NULL, c_poz = NULL
            WHERE samochod_id = $1';

    BazaPg::sqlZapytanie('usunPozOdbCzyt', $sql, array($samochod_id));
    
    echo 'Pozycje odbioru i przeczytania dla samochodu: ' . $samochod_id . ' zostały usunięte z bazy.';
}
