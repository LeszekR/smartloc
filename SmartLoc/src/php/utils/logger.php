<?php

//------------------------------------------------------------------------------
function logDebug($info) {
    logIt($info, 'DEBUG');
}
//------------------------------------------------------------------------------
function logErrorHttp($info) {
    logIt($info, 'ERROR_HTTP');
}
//------------------------------------------------------------------------------
function logErrorDb($info) {
    logIt($info, 'ERROR_DB');
}
//------------------------------------------------------------------------------
function logErrorOther($info) {
    logIt($info, 'ERROR_OTHER');
}

//------------------------------------------------------------------------------
function logIt($info, $logType) {
    $logFile = __DIR__ . '/../../log/smartloc.log';
    $czas = date('y-m-d H:i:s', time());
    $logEntry = $czas . ' ' . $logType . ': ' . $info . "\n";
    file_put_contents($logFile, $logEntry, FILE_APPEND | LOCK_EX);
//    error_log($logEntry, 3, $logFile);
}
