<?php

//------------------------------------------------------------------------------
function wyslijWiadKierowcy($samochod_wiadomosc, $tresc='') {

    $samochod_id = (int)$samochod_wiadomosc[0];
    $wiadomosc_id = (int)$samochod_wiadomosc[1];
    
    BazaPg::Begin();
    $telefon = sqlSelect("public.sl_kierowca", "telefon", "samochod_id = $samochod_id");
    
    if ($tresc === '')
        $tresc = sqlSelect("smartloc.wiadomosc", "tresc", "id=$wiadomosc_id");
    
    
    // UZUPEŁNIĆ: wysłać tę wiadomość do kierowcy sms lub przez sieć
    // ...

    BazaPg::Commit();
}
