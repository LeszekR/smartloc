<?php

function sendHttp($data) {
    if (isset($_GET['previousDataHash']) && !empty($_GET['previousDataHash'])) {
        if ($_GET['previousDataHash'] !== md5($data)) {
            echo $data;
        }
    }
    else {
        echo $data;
    }
}

//------------------------------------------------------------------------------
function makeJson($data, $name) {
    $data = json_encode($data);
    $data = str_replace('null', '""', $data);
    return '{"' . $name . '":' . $data . '}';
}

//------------------------------------------------------------------------------
function sendCleanBuffer($data) {
    ob_end_clean();
    ob_start(null, 0, PHP_OUTPUT_HANDLER_CLEANABLE);
    echo $data;
}
