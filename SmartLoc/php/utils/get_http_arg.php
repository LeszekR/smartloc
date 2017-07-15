<?php


//------------------------------------------------------------------------------
function getPost($argName, $continueOnEmpty = true, $type = 'text') {
    return getHttpArg($_POST, $argName, $continueOnEmpty, $type);
}


//------------------------------------------------------------------------------
function getGet($argName, $continueOnEmpty = true, $type = 'text') {
    return getHttpArg($_GET, $argName, $continueOnEmpty, $type);
}

//------------------------------------------------------------------------------
function getHttpArg($httpArgs, $argName, $continueOnEmpty = true, $type = 'text') {

    if (isset($httpArgs[$argName]) && !empty($_httpArgsArr[$argName])) {
        switch ($type) {
            case 'text' :
                return sanitizeText($_httpArgsArr[$argName]);
                break;
            case 'password':
                return sanitizePassword($_httpArgsArr[$argName]);
                break;
        }
    }
    else if ($continueOnEmpty) {
        return '';
    }
    else {
        require $ROOT . '/php/utils/send_http_response.php';
        sendHttpResponse(400, 'brak_argumentu_post');
    }
}
