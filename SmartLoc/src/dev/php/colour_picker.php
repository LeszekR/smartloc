<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../../php/utils/colours_make.php';
require __DIR__ . '/../../php/utils/send_data.php';

//------------------------------------------------------------------------------
function getColorArray($kolory, $colorIdx) {
    $colorArray = array();
    $keysAll = array_keys($kolory);
    foreach ($keysAll as $color) {
        $colorArray[$color] = $kolory[$color][$colorIdx];
    }
    return $colorArray;
}

//------------------------------------------------------------------------------
$colorIdx = getColorIndex();
$colorArray = getColorArray($kolory, $colorIdx);
$colorCssTemplate = getColorCssTemplate();
//$colorCssTemplate = str_replace('"', '\"', $colorCssTemplate);

$colorArrayAndTemplate = array();
$colorArrayAndTemplate['colorArray'] = $colorArray;
$colorArrayAndTemplate['colorCssTemplate'] = $colorCssTemplate;
$dataToSend = makeJson($colorArrayAndTemplate, "colorArrayAndTemplate");

echo $dataToSend;

