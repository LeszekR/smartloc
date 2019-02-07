<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../utils/colors_make.php';
require __DIR__ . '/../utils/send_data.php';

//------------------------------------------------------------------------------
function makeColorArray($kolory, $colorIdx) {
    $colorArray = array();
    $keysAll = array_keys($kolory);
    foreach ($keysAll as $color) {
        $colorArray[$color] = $kolory[$color][$colorIdx];
    }
    return $colorArray;
}

//------------------------------------------------------------------------------
$kolory = getColorArray();
$colorIdx = getColorIndex();
$colorArray = makeColorArray($kolory, $colorIdx);
$colorCssTemplate = getColorCssTemplate();

$colorArrayAndTemplate = array();
$colorArrayAndTemplate['colorArray'] = $colorArray;
$colorArrayAndTemplate['colorCssTemplate'] = $colorCssTemplate;
$data = makeJson($colorArrayAndTemplate, "colorArrayAndTemplate");

//echo $data;
sendCleanBuffer($data);

