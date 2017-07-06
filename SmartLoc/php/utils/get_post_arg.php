<?php

function getPost($argName, $continueOnEmpty = true, $type = 'text') {

    if (isset($_POST[$argName]) && !empty($_POST[$argName])) {
        switch ($type) {
            case 'text' :
                return sanitizeText($_POST[$argName]);
                break;
            case 'password':
                return sanitizePassword($_POST[$argName]);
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
