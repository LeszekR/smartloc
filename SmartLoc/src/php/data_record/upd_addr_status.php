<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . './src/php/utils/get_http_arg.php';
require $ROOT . './src/php/database/database_ready_functions.php';


$addrId = getPost('addrId');
$ordNo = getPost('ordNo');
$status = getPost('status');

if (($addrId === '' && $ordNo === '' ) || $status === '') {
    require $ROOT . './src/php/utils/send_http_response.php';
    sendHttpResponse(400, 'Błąd - brak argumentu dla updAddrStatus lub updOrdStatus.');
}
else {

    try {
        if ($addrId !== '') {
            updAddrStatus($addrId, $status);
        }
        else {
            updOrdStatus($ordNo, $status);
        }
        echo 'ok';
    }
    catch (Exception $ex) {
        
    }
}
