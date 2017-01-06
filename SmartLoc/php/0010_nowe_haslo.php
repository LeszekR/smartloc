<?php

$timeTarget = 0.5; // 50 milliseconds 
//$cost = 8;
//do {
//    $cost++;
//    $start = microtime(true);
//    password_hash("rm2002", PASSWORD_BCRYPT, ["cost" => $cost]);
//    $end = microtime(true);
//} while (($end - $start) < $timeTarget);
//
//echo "Appropriate Cost Found: " . $cost . "\n";

$options = [
    'cost' => 11,
    'salt' => mcrypt_create_iv(22, MCRYPT_DEV_URANDOM),
];
$hash = password_hash("rm2002", PASSWORD_BCRYPT, $options);
echo $hash;

echo '<br><br>';

if (password_verify("rm2002", $hash))
    echo "ok";
else
    echo "inne";
?>