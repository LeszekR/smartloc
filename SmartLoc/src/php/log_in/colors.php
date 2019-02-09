<?php

require __DIR__ . '/../webpage/colors_make.php';
require __DIR__ . '/../utils/send_data.php';

//------------------------------------------------------------------------------
function prepColorsCssFile() {
    $kolory = getColorArray();
    return makeColorCssFile($kolory);
}

//------------------------------------------------------------------------------
$plikGotowy = prepColorsCssFile();
header('Content-Type: text/css');
setcookie('kolor', $colorIndex, -1, '/');

sendCleanBuffer($plikGotowy);
