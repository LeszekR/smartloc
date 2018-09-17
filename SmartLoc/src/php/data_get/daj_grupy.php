<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../database/database_simple_requests.php';

//------------------------------------------------------------------------------
$data = sqlSelect('',"smartloc.grupa");
echo makeJson($data, 'grupy');

