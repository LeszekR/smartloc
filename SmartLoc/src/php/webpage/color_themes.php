<?php

getColorThemes();

//------------------------------------------------------------------------------
function getColorThemes() {
    require __DIR__ . '/../database/database_ready_functions.php';
    $colorThemes = selColorThemes();
    $colorThemesArr = makeColorThemesArr($colorThemes);
    $data = makeJson($colorThemesArr, "colorThemes");
    sendCleanBuffer($data);
}

//------------------------------------------------------------------------------
function makeColorThemesArr($colorThemes) {
    $colorThemesArr = array();
    foreach ($colorThemes as $theme) {
        $colorThemesArr[$theme['id']] = $theme['nazwa'];
    }
    return $colorThemesArr;
}
