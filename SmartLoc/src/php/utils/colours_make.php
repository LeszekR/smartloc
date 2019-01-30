<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../utils/sanitation.php';

//------------------------------------------------------------------------------
$kolory = array(
    "jest_ok_backcolor"      => array("lightgreen", "rgb(183,255,183)", "rgb(255,183,255)", "rgb(183,183,255)"),
    "ostrzez_backcolor" => array("yellow", "rgb(255,25 5,201)", "rgb(255,201,255)", "rgb(201,201,255)"),
    "alarm_backcolor"       => array("white", "rgb(255,143,143)", "rgb(255,176,255)", "rgb(176,176,255)"),
    "nieakt_backcolor"      => array("rgb(222,255,225)", "rgb(225,255,225)", "rgb(224,224,224)", "rgb(224,224,224)"),
    "nieakt_textcolor"    => array("gray", "rgb(150,150,150)", "rgb(150,150,150)", "rgb(150,150,150)"),
    "przyc_backcolor"   => array("linear-gradient(white, #e8e8e8)", "rgb(255,226,101)", "white", "white"),
    "przyc_textcolor" => array("black", "black", "black", "black"),
    "przyc_hover_backcolor"   => array("linear-gradient(#ededed, #c8c8c8)", "rgb(246,199,0)", "rgb(173,173,173)", "rgb(173,173,173)"),
    "przyc_hover_textcolor" => array("black", "black", "white", "white"),
    "przyc_active_backcolor"   => array("linear-gradient(#ededed, #c8c8c8)", "rgb(51,153,102)", "rgb(173,173,173)", "rgb(173,173,173)"),
    "przyc_active_textcolor" => array("black", "rgb(255,226,101)", "white", "white"),
    "szyba_backcolor"  => array("rgba(200,200,200,0.0)", "rgba(225,225,225,0.0)", "rgba(217,217,217,0.0)", "rgba(217,217,217,0.0)"),
    "okno_backcolor"   => array("linear-gradient(#dbdbdb, #c4c4c4)", "rgb(166,192,173)", "rgb(230,217,230)", "rgb(217,217,230)"),
    "dialog_backcolor" => array("rgba(250,250,250,0.0)", "rgba(250,250,250,0.0)", "rgba(250,250,250,0.0)", "rgba(250,250,250,0.0)"),
    "sam_backcolor"      => array("white", "white", "white", "white"),
    "sam_wybr_backcolor"  => array("rgb(222,255,225)", "rgb(225,255,225)", "rgb(224,224,224)", "rgb(224,224,224)"),
    "sam_hover_backcolor" => array("rgb(202,236,205)", "rgb(239,255,239)", "rgb(173,173,173)", "rgb(173,173,173)"),
    "sam_chkb_backcolor"  => array("rgb(255,183,183)", "rgb(255,183,183)", "rgb(255,183,183)", "rgb(255,183,183)"),
    "wiad_wych_backcolor"      => array("rgb(202,236,205)", "rgb(225,255,255)", "rgb(243,243,243)", "rgb(243,243,243)"),
    "wiad_prz_backcolor"       => array("rgb(236,253,195)", "rgb(251,254,222)", "rgb(204,204,204)", "rgb(204,204,204)"),
    "wiad_wych_hover_backcolor" => array("rgb(234,234,234)", "rgb(255,226,101)", "rgb(173,173,173)", "rgb(173,173,173)"),
    "wiad_prz_hover_backcolor"  => array("rgb(234,234,234)", "rgb(255,226,101)", "rgb(173,173,173)", "rgb(173,173,173)"),
    "wiad_wych_wybr_backcolor"  => array("lightgray", "rgb(133,209,133)", "white", "white"),
    "wiad_prz_wybr_backcolor"   => array("lightgray", "rgb(133,209,133)", "white", "white"),
    "zdj_duze_backcolor" => array("gray", "rgb(102,102,102)", "rgb(102,102,102)", "rgb(102,102,102)"),
    "bord_okno_bordcolor" => array("#919191", "rgba(102,102,102,0.5)", "rgba(102,102,102,0.5)", "rgba(102,102,102,0.5)"),
    "bord_tab_bordcolor"  => array("#e0e0e0", "lightgray", "rgb(102,102,102)", "rgb(102,102,102)"),
    "bord_tab_bordpixel"    => array("1px solid", "1px solid", "1px solid", "1px solid"),
    "bord_cienki_bordpixel" => array("1px solid", "1px solid", "1px solid", "1px solid"),
    "bord_gruby_bordpixel"  => array("1px solid", "1px solid", "2px solid", "1px solid")
);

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
        $colorIdx = 1;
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
function getColorCss($kolory) {
    $colorIndex = getColorIndex();
    $plikGotowy = getColorCssTemplate();

    $klucze = array_keys($kolory);

    for ($i = 0; $i < sizeof($kolory); $i++) {
        $cssKey = $klucze[$i];
        $new = $kolory[$cssKey][$colorIndex];

        if (strpos($new, 'gradient') !== false) {            
            $new = 'white; background: ' . $new;
        }

        $plikGotowy = str_replace($cssKey, $new, $plikGotowy);
    }

    return $plikGotowy;
}
