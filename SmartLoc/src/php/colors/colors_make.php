<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../database/database_ready_functions.php';

//==============================================================================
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
function cutTheme($theme) {
    unset($theme['id']);
    unset($theme['skasowany']);
    unset($theme['nazwa']);
    return $theme;
}

//==============================================================================
function saveTheme($name, $theme, $id) {
    if ($id && isThemeLocked($id)) {
        return false;
    }

    $columnsColors = getColumnsColors($theme);
    $columnsStr = $columnsColors[0];
    $themeArr = $columnsColors[1];
    $columnsStr = 'nazwa' . $columnsStr;
    array_unshift($themeArr, $name);
    if ($id === '') {
        insIdColorTheme($columnsStr, $themeArr);
    }
    else {
        $columnValueStr = columnValueString($columnsStr, 2);
        array_unshift($themeArr, strval($id));
        updColorTheme($columnValueStr, $themeArr);
    }
    return getColorthemes();
}

//------------------------------------------------------------------------------
function getColumnsColors($theme) {
    $themeAssoc = get_object_vars($theme);
    $columnsStr = '';
    $themeArr = [];
    foreach (array_keys($themeAssoc) as $column) {
        $columnsStr .= ',' . $column;
        array_push($themeArr, $themeAssoc[$column]);
    }
    return [$columnsStr, $themeArr];
}

//==============================================================================
function getColorCssTemplate() {
    $template = __DIR__ . '/../../css/0010_kolory.css';
    return file_get_contents($template);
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

//==============================================================================
function getColorThemes() {
    $colorThemes = selColorThemes();
    $colorThemesArr = makeColorThemesArr($colorThemes);
    return makeJson($colorThemesArr, "colorThemes");
}

//------------------------------------------------------------------------------
function makeColorThemesArr($colorThemes) {
    $colorThemesArr = array();
    foreach ($colorThemes as $theme) {
        $colorThemesArr[$theme['id']] = $theme['nazwa'];
    }
    return $colorThemesArr;
}

//==============================================================================
function deleteTheme($id) {
    if (isThemeLocked($id)) {
        return false;
    }
    delColorTheme($id);
    return getColorThemes();
}

//------------------------------------------------------------------------------
function isThemeLocked($id) {
    $locked = sqlSelect('isThemeLocked', 'smartloc.kolor_motyw', 'zablokowany', 'id=$1', [$id]);
    return $locked === 't';
}
