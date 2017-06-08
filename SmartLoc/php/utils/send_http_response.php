<?php

//------------------------------------------------------------------------------
function sendHttpResponse($status, $dictionaryKey, $terminate = true) {

    $dictionary = dajSlownik(false);
    $msg = $dictionary[$dictionaryKey];


//    // header
    httpHeader($status);

//    switch ($status) {
//
//        /* dodać wszystkie potrzebne headery w miarę ich pojawiania się w programie */
//
//        case 400:
//            header('HTTP/1.1 400 Bad Request');
//            break;
//        case 401:
//            header('HTTP/1.1 401 Unauthorised');
//            break;
//        case 403:
//            header('HTTP/1.1 403 Forbidden');
//            break;
//    }

    // log error message
    if ($status >= 400 && status < 500)
        logError('ERROR: HTTP status ' . $status . '; msg:' . $msg);

    // send http response
    echo $msg;

    // end program
    if ($terminate)
        exit(1);
}

//------------------------------------------------------------------------------
function httpHeader($status) {
    switch ($status) {

        case 100:
            header('HTTP/1.1 100 Continue');
            break;

        case 101:
            header('HTTP/1.1 101 Switching Protocols');
            break;

        case 102:
            header('HTTP/1.1 102 Processing');    //(WebDAV; RFC 2518)
            break;

        case 103:
            header('HTTP/1.1 103 Checkpoint');
            break;

        case 103:
            header('HTTP/1.1 103 Early Hints');
            break;

        case 200:
            header('HTTP/1.1 200 OK');
            break;

        case 201:
            header('HTTP/1.1 201 Created');
            break;

        case 202:
            header('HTTP/1.1 202 Accepted');
            break;

        case 203:
            header('HTTP/1.1 203 Non-Authoritative Information');    //(since HTTP/1.1)
            break;

        case 204:
            header('HTTP/1.1 204 No Content');
            break;

        case 205:
            header('HTTP/1.1 205 Reset Content');
            break;

//        case 206:
//            header('HTTP/1.1 206 Partial Content');    //(RFC 7233)
//            break;
//
//        case 207:
//            header('HTTP/1.1 207 Multi-Status');    //(WebDAV; RFC 4918)
//            break;
//
//        case 208:
//            header('HTTP/1.1 208 Already Reported');    //(WebDAV; RFC 5842)
//            break;
//
//        case 226:
//            header('HTTP/1.1 226 IM Used');    //(RFC 3229)
//            break;
//
//        case 2xx:
//            header('HTTP/1.1 2xx Success[edit]');
//            break;

        case 300:
            header('HTTP/1.1 300 Multiple Choices');
            break;

        case 301:
            header('HTTP/1.1 301 Moved Permanently');
            break;

        case 302:
            header('HTTP/1.1 302 Found');
            break;

        case 303:
            header('HTTP/1.1 303 See Other (since HTTP/1.1)');    //(since HTTP/1.1)
            break;

        case 304:
            header('HTTP/1.1 304 Not Modified');    //(RFC 7232)
            break;

//        case 305:
//            header('HTTP/1.1 305 Use Proxy');    //(since HTTP/1.1)
//            break;
//
//        case 306:
//            header('HTTP/1.1 306 Switch Proxy');
//            break;
//
//        case 307:
//            header('HTTP/1.1 307 Temporary Redirect');    //(since HTTP/1.1)
//            break;
//
//        case 308:
//            header('HTTP/1.1 308 Permanent Redirect');    //(RFC 7538)
//            break;
//
//        case 3xx:
//            header('HTTP/1.1 3xx Redirection[edit]');
//            break;

        case 400:
            header('HTTP/1.1 400 Bad Request');
            break;

        case 401:
            header('HTTP/1.1 401 Unauthorized');    //(RFC 7235)
            break;

        case 402:
            header('HTTP/1.1 402 Payment Required');
            break;

        case 403:
            header('HTTP/1.1 403 Forbidden');
            break;

//        case 404:
//            header('HTTP/1.1 404 error on Wikipedia');
//            break;

        case 404:
            header('HTTP/1.1 404 Not Found');
            break;

        case 405:
            header('HTTP/1.1 405 Method Not Allowed');
            break;

        case 406:
            header('HTTP/1.1 406 Not Acceptable');
            break;

        case 407:
            header('HTTP/1.1 407 Proxy Authentication Required');    //(RFC 7235)
            break;

        case 408:
            header('HTTP/1.1 408 Request Timeout');
            break;

//        case 409:
//            header('HTTP/1.1 409 Conflict');
//            break;
//
//        case 410:
//            header('HTTP/1.1 410 Gone');
//            break;
//
//        case 411:
//            header('HTTP/1.1 411 Length Required');
//            break;
//
//        case 412:
//            header('HTTP/1.1 412 Precondition Failed');    //(RFC 7232)
//            break;
//
//        case 413:
//            header('HTTP/1.1 413 Payload Too Large');    //(RFC 7231)
//            break;
//
//        case 414:
//            header('HTTP/1.1 414 URI Too Long');    //(RFC 7231)
//            break;
//
//        case 415:
//            header('HTTP/1.1 415 Unsupported Media Type');
//            break;
//
//        case 416:
//            header('HTTP/1.1 416 Range Not Satisfiable');    //(RFC 7233)
//            break;
//
//        case 417:
//            header('HTTP/1.1 417 Expectation Failed');
//            break;
//
//        case 418:
//            header('HTTP/1.1 418 I'm a teapot');    //(RFC 2324)
//            break;
//
//        case 420:
//            header('HTTP/1.1 420 Enhance Your Calm');    //(Twitter)
//            break;
//
//        case 420:
//            header('HTTP/1.1 420 Method Failure');    //(Spring Framework)
//            break;
//
//        case 421:
//            header('HTTP/1.1 421 Misdirected Request');    //(RFC 7540)
//            break;
//
//        case 422:
//            header('HTTP/1.1 422 Unprocessable Entity');    //(WebDAV; RFC 4918)
//            break;
//
//        case 423:
//            header('HTTP/1.1 423 Locked');    //(WebDAV; RFC 4918)
//            break;
//
//        case 424:
//            header('HTTP/1.1 424 Failed Dependency');    //(WebDAV; RFC 4918)
//            break;
//
//        case 426:
//            header('HTTP/1.1 426 Upgrade Required');
//            break;
//
//        case 428:
//            header('HTTP/1.1 428 Precondition Required');    //(RFC 6585)
//            break;
//
//        case 429:
//            header('HTTP/1.1 429 Too Many Requests');    //(RFC 6585)
//            break;
//
//        case 431:
//            header('HTTP/1.1 431 Request Header Fields Too Large');    //(RFC 6585)
//            break;
//
//        case 440:
//            header('HTTP/1.1 440 Login Time-out');
//            break;
//
//        case 444:
//            header('HTTP/1.1 444 No Response');
//            break;
//
//        case 449:
//            header('HTTP/1.1 449 Retry With');
//            break;
//
//        case 450:
//            header('HTTP/1.1 450 Blocked by Windows Parental Controls');    //(Microsoft)
//            break;
//
//        case 451:
//            header('HTTP/1.1 451 Redirect');
//            break;
//
//        case 451:
//            header('HTTP/1.1 451 Unavailable For Legal Reasons (RFC 7725)');    //(RFC 7725)
//            break;
//
//        case 495:
//            header('HTTP/1.1 495 SSL Certificate Error');
//            break;
//
//        case 496:
//            header('HTTP/1.1 496 SSL Certificate Required');
//            break;
//
//        case 497:
//            header('HTTP/1.1 497 HTTP Request Sent to HTTPS Port');
//            break;
//
//        case 498:
//            header('HTTP/1.1 498 Invalid Token');    //(Esri)
//            break;
//
//        case 499:
//            header('HTTP/1.1 499 Client Closed Request');
//            break;
//
//        case 499:
//            header('HTTP/1.1 499 Token Required');    //(Esri)
//            break;
//
//        case 4xx:
//            header('HTTP/1.1 4xx Client errors[edit]');
//            break;

        case 500:
            header('HTTP/1.1 500 Internal Server Error');
            break;

        case 501:
            header('HTTP/1.1 501 Not Implemented');
            break;

        case 502:
            header('HTTP/1.1 502 Bad Gateway');
            break;

        case 503:
            header('HTTP/1.1 503 Service Unavailable');
            break;

        case 504:
            header('HTTP/1.1 504 Gateway Timeout');
            break;

        case 505:
            header('HTTP/1.1 505 HTTP Version Not Supported');
            break;

//        case 506:
//            header('HTTP/1.1 506 Variant Also Negotiates');    //(RFC 2295)
//            break;

        case 507:
            header('HTTP/1.1 507 Insufficient Storage');    //(WebDAV; RFC 4918)
            break;

        case 508:
            header('HTTP/1.1 508 Loop Detected');    //(WebDAV; RFC 5842)
            break;

//        case 509:
//            header('HTTP/1.1 509 Bandwidth Limit Exceeded');    //(Apache Web Server/cPanel)
//            break;
//
//        case 510:
//            header('HTTP/1.1 510 Not Extended');    //(RFC 2774)
//            break;

        case 511:
            header('HTTP/1.1 511 Network Authentication Required');    //(RFC 6585)
            break;

        case 520:
            header('HTTP/1.1 520 Unknown Error');
            break;

        case 521:
            header('HTTP/1.1 521 Web Server Is Down');
            break;

        case 522:
            header('HTTP/1.1 522 Connection Timed Out');
            break;

        case 523:
            header('HTTP/1.1 523 Origin Is Unreachable');
            break;

        case 524:
            header('HTTP/1.1 524 A Timeout Occurred');
            break;

        case 525:
            header('HTTP/1.1 525 SSL Handshake Failed');
            break;

        case 526:
            header('HTTP/1.1 526 Invalid SSL Certificate');
            break;

        case 527:
            header('HTTP/1.1 527 Railgun Error');
            break;

        case 530:
            header('HTTP/1.1 530 Site is frozen');
            break;
    }
}