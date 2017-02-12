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
