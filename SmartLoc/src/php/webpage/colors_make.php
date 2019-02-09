<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../database/database_ready_functions.php';

//------------------------------------------------------------------------------
function getColorIndex() {
    $colorIdx = null;

    if (isset($_GET['kolor']) && $_GET['kolor'] !== "") {
        $colorIdx = sanitizeText($_GET['kolor']);
    }
    else if (isset($_COOKIE['kolor'])) {
        $colorIdx = sanitizeText($_COOKIE['kolor']);
    }
    else {
        $colorIdx = 2;
    }
    $colorIdx = intval($colorIdx);

    return $colorIdx;
}

//------------------------------------------------------------------------------
function getColorCssTemplate() {
    $template = __DIR__ . '/../../css/0010_kolory.css';
    return file_get_contents($template);
}

//------------------------------------------------------------------------------
function cutTheme($theme) {
    unset($theme['id']);
    unset($theme['skasowany']);
    unset($theme['nazwa']);
    return $theme;
}

//------------------------------------------------------------------------------
function makeColorCssFile($kolory) {
    $plikGotowy = getColorCssTemplate();

    $klucze = array_keys($kolory);

    for ($i = 0; $i < sizeof($kolory); $i++) {
        $cssPlacehold = $klucze[$i];
        $new = $kolory[$cssPlacehold];

        if (strpos($new, 'gradient') !== false) {
            $new = 'white; background: ' . $new;
        }

        $plikGotowy = str_replace($cssPlacehold, $new, $plikGotowy);
    }
    return $plikGotowy;
}

