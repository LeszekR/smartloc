<?php

require __DIR__ . '/../utils/colors_make.php';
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

//ob_end_clean();
//ob_start(null, 0, PHP_OUTPUT_HANDLER_CLEANABLE);
//echo $plikGotowy;

sendCleanBuffer($plikGotowy);
