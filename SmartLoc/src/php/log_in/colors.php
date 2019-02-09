<?php

require __DIR__ . '/../webpage/colors_make.php';

//------------------------------------------------------------------------------
function prepColorsCssFile() {
    $colorIdx = getColorIndex();
    $theme = selTheme($colorIdx);
    $colorArray = cutTheme($theme);
    return makeColorCssFile($colorArray, $colorIdx);
}

//------------------------------------------------------------------------------
$plikGotowy = prepColorsCssFile();
header('Content-Type: text/css');

sendCleanBuffer($plikGotowy);
