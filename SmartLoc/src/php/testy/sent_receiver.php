<?php

receiveSent();

//------------------------------------------------------------------------------
function receiveSent() {

    //$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));

    $postVars = '';
    $getVars = '';
    $putVars = '';

    if (!empty($_GET)) {
        $getVars = var_export($_GET, true);
    }
    if (!empty($_POST)) {
        $postVars = var_export($_POST, true);
    }
    if (!empty($_PUT)) {
        $putVars = var_export($_PUT, true);
    }

    $tx = var_export(apache_request_headers(), true) . "\n\n";
    $tx .= "GET:\n" . $getVars . "\n\nPOST:\n" . $postVars . "\n\nPUT:\n" . $putVars;

    $rand = rand(1001,9999);
    $file = __DIR__ . '/../testy/sentLog/sentLog_' . date('ymd_His', time()). '_' . $rand . '.txt';
    $logFile = fopen($file, 'w') or die("Nie udalo sie utworzyc pliku " . $file);
    fwrite($logFile, $tx);
    fclose($logFile);
    chmod($file, 777);

    echo $tx;
}
