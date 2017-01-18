<?php

//------------------------------------------------------------------------------
function oczyscPlik($nazwa_pliku) {
    return oczysc($nazwa_pliku, '/[^a-zA-Z0-9]/', '_');
}

//------------------------------------------------------------------------------
function sanitizeText($tx) {
//    return oczysc($tx, '/[^a-zA-Z0-9ąĄćĆęĘłŁńŃóÓśŚżŻźŹ\^\.\*\ \-~>]/', '~');
    return oczysc($tx, '/[<\/\\\(\)=\{\}\[\]]#$/', '~');
}

//------------------------------------------------------------------------------
function oczyscHaslo($haslo) {
    return oczysc($haslo, '/[^a-zA-Z0-9ąĄćĆęĘłŁńŃóÓśŚżŻźŹ~!@#$%^&*=+|?,]/', '');
}

//------------------------------------------------------------------------------
function oczysc($tx, $regex, $wstaw) {
    $tx = preg_replace($regex, $wstaw, $tx);
    $tx = htmlspecialchars($tx);
    return $tx;
}
