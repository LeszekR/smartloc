<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . '/php/utils/get_http_arg.php';

$addrId = getPost('addrId');
$ordNo = getPost('ordNo');
$statusCode = getPost('status');

if (($addrId === '' && $ordNo === '' ) || $statusCode === '') {
    require $ROOT . '/php/utils/send_http_response.php';
    sendHttpResponse(400, 'Błąd - brak argumentu dla updAddrStatus lub updOrdStatus.');
}

else {
    require $ROOT . '/php/database/database_ready_functions.php';
    
    $status = $statusCode === '0' ? false : true;

    if ($addrId !== '') {
        updAddrStatus($addrId, $status);
    }
    else {
        updOrdStatus($ordNo, $status);
    }

    echo 'ok';
}
