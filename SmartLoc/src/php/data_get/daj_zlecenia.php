<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../database/database_ready_functions.php';


//------------------------------------------------------------------------------
$data = selOrdersAll();
sendHttp(makeJson($data, 'zlecenia'));
