<?php

echo makePassword(15);

//------------------------------------------------------------------------------
function makePassword($length) {
    $chars = [];
    $k = 0;

    $nChars = rand(0, $length - 6) + 2;
    for ($i = 0; $i < $nChars; $i++) {
        $chars[$i + $k] = substr('ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz', rand(0, 51), 1);
    }
    $k = $i;
    $nChars = rand(0, $length - 4 - $k) + 2;
    for ($i = 0; $i < $nChars; $i++) {
        $chars[$i + $k] = substr('0123456789', rand(0, 9), 1);
    }
    $k += $i;
    $nChars = rand(0, $length - 2 - $k) + 2;
    for ($i = 0; $i < $nChars; $i++) {
        $chars[$i + $k] = substr('~!@#$%&=+|?,', rand(0, 11), 1);
    }
    shuffle($chars);
    $password = '';
    foreach ($chars as $character) {
        $password .= $character;
    }
    return $password;
}

//------------------------------------------------------------------------------
function makePasswordAllChars($length) {
    $chars = [];
    for ($i = 0; $i < $length; $i++) {
        $chars[$i] = substr('ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789~!@#$%&=+|?,', rand(0, 73), 1);
    }
    shuffle($chars);
    $password = '';
    foreach ($chars as $character) {
        $password .= $character;
    }
    return $password;
}

//$timeTarget = 0.5; // 50 milliseconds 
////$cost = 8;
////do {
////    $cost++;
////    $start = microtime(true);
////    password_hash("rm2002", PASSWORD_BCRYPT, ["cost" => $cost]);
////    $end = microtime(true);
////} while (($end - $start) < $timeTarget);
////
////echo "Appropriate Cost Found: " . $cost . "\n";
//
//$options = [
//    'cost' => 11,
//    'salt' => mcrypt_create_iv(22, MCRYPT_DEV_URANDOM),
//];
//$hash = password_hash("rm2002", PASSWORD_BCRYPT, $options);
//echo $hash;
//
//echo '<br><br>';
//
//if (password_verify("rm2002", $hash))
//    echo "ok";
//else
//    echo "inne";
//?>