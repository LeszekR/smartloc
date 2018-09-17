<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../utils/get_http_arg.php';
require __DIR__ . '/../database/database_ready_functions.php';


$addrId = getPost('addrId');
$ordNo = getPost('ordNo');
$status = getPost('status');

if (($addrId === '' && $ordNo === '' ) || $status === '') {
    require __DIR__ . '/../utils/send_http_response.php';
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
