<?php

require __DIR__ . '/colors_make.php';

//------------------------------------------------------------------------------
$plikGotowy = prepColorsCssFile();
header('Content-Type: text/css');
sendCleanBuffer($plikGotowy);

//------------------------------------------------------------------------------
function prepColorsCssFile() {
    $colorIdx = getColorIndex();
    $theme = selTheme($colorIdx);
    $colorArray = cutTheme($theme);
    return makeColorCssFile($colorArray, $colorIdx);
}
