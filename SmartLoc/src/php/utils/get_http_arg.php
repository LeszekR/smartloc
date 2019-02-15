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

    if (isset($httpArgs[$argName]) && !empty($httpArgs[$argName])) {
        switch ($type) {
            case 'text' :
                return sanitizeText($httpArgs[$argName]);
                break;
            case 'password':
                return sanitizePassword($httpArgs[$argName]);
                break;
            case 'json':
                $argRaw = $httpArgs[$argName];
                $argDecoded = htmlspecialchars_decode($argRaw);
                $argObjOrArr = json_decode($argDecoded);
                return $argObjOrArr;
//                return json_decode(htmlspecialchars_decode($httpArgs[$argName]));
                break;
        }
    }
    else if ($continueOnEmpty) {
        return '';
    }
    else {
    //$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
        require __DIR__ . '/../utils/send_http_response.php';
        sendHttpResponse(400, 'brak_argumentu_post');
        return false;
    }
}
