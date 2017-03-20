<?php

function sendHttpAccessDenied($msg, $terminate=true) {
    header('HTTP/1.1 401 Access Denied');
    echo $msg;
    
    if ($terminate) {
        exit (1);
    }
}
