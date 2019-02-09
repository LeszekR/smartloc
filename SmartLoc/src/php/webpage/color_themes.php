<?php

getColorThemes();

//------------------------------------------------------------------------------
function getColorThemes() {
    require __DIR__ . '/../database/database_ready_functions.php';
    $colorThemes = selColorThemes_MOCK();
    $data = makeJson($colorThemes, "colorThemes");
    sendCleanBuffer($data);
}

//------------------------------------------------------------------------------
function selColorThemes_MOCK() {
    return array(
        "0" => "szary z serwera",
        "1" => "zielony z serwera",
        "2" => "niebieski z serwera",
        "3" => "żółty słonik z serwera"
    );
}
