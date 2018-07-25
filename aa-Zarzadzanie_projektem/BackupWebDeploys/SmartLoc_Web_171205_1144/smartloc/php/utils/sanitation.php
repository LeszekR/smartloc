<?php

//------------------------------------------------------------------------------
function sanitizeFileName($nazwa_pliku) {
    return sanitize($nazwa_pliku, '/[^a-zA-Z0-9]/', '_');
}

//------------------------------------------------------------------------------
function sanitizeText($tx) {
//    return oczysc($tx, '/[^a-zA-Z0-9ąĄćĆęĘłŁńŃóÓśŚżŻźŹ\^\.\*\ \-~>]/', '~');
    return sanitize($tx, '/[<\/\\\(\)=\{\}\[\]#$]/', '~');
}

//------------------------------------------------------------------------------
function sanitizePassword($haslo) {
    return sanitize($haslo, '/[^a-zA-Z0-9ąĄćĆęĘłŁńŃóÓśŚżŻźŹ~!@#$%&=+|?,]/', '');
}

//------------------------------------------------------------------------------
function sanitize($tx, $regex, $wstaw) {
    $tx = preg_replace($regex, $wstaw, $tx);
    $tx = htmlspecialchars($tx);
    return $tx;
}
