<?php

if (isset($_POST['samochod_id'])) {
    $samochod_id = $_POST['samochod_id'];
    usunOstPozycje($samochod_id);
}

//------------------------------------------------------------------------------
// ==> USUNĄĆ - funkcja tylko do testów
function usunOstPozycje($samochod_id) {

    require $ROOT . './src/php/database/database_engine.php';

    $sql = 'DELETE FROM smartloc.pozycja 
            WHERE samochod_id = $1 
            AND pozycja.id > 1960 AND NOT EXISTS (
                SELECT * FROM smartloc.wiadomosc
                WHERE o_poz = pozycja.id OR c_poz = pozycja.id)';

    BazaPg::sqlZapytanie('usunOstPozycje', $sql, array($samochod_id));

    echo 'Ostatnie zapisane pozycje samochodu: ' . $samochod_id . ' zostały usunięte z bazy.';
}
