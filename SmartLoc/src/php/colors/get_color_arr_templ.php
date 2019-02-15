<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../colors/colors_make.php';

//------------------------------------------------------------------------------
function makeColorArrayAndTemplate($colorIdx) {
    $theme = selTheme($colorIdx);
    $colorArray = cutTheme($theme);

    $colorCssTemplate = getColorCssTemplate();

    $colorArrayAndTemplate = array();
    $colorArrayAndTemplate['themeId'] = $colorIdx;   
    $colorArrayAndTemplate['colorArray'] = $colorArray;
    $colorArrayAndTemplate['colorCssTemplate'] = $colorCssTemplate;
    return makeJson($colorArrayAndTemplate, "colorArrayAndTemplate");
}

//------------------------------------------------------------------------------
$colorIdx = getColorIndex();
$data = makeColorArrayAndTemplate($colorIdx);

setcookie('kolor', $colorIdx, -1, '/');
sendCleanBuffer($data);

