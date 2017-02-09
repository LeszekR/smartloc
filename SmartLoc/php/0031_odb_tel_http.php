<?php

//------------------------------------------------------------------------------
if (isset($_POST['w']) && !empty($_POST['w'])) {

    
    // ==> WYMIENIĆ na pobieranie telefonu z otwartej sesji
//    session_start();
//    $phone = sanitizeText($_SESSION['phone']);
//    /* prowizorka */ $phone = '692704802';
    /* prowizorka */ $phone = '607572007';

    require '0013_zapisz_wiad_telef.php';

    receiveMsgFromPhone($phone);
}
