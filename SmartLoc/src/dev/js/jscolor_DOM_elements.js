"use strict";
 
 
// =============================================================================
// jscolor takes all class parameters as string from DOM element's class list.
// Then it creates new jscolor object to which it adds fields retrieving them from the string.
// Finally it replaces the whole 'jscolor' class name and its parameters in the 
// DOM element's class list with  just 'jscoloractive' class leaving the 
// DOM element clean for browser to render.
//
// inlineCss: all placeholders used in '0010_kolory.css' here have to be stripped 
// of their final part of type: 'color', 'hover', activ'.
// (e.g. 'przyc__back_IDLE', 'przyc__back_HOVR', 'przyc__back_ACTV' here has to be 
// cut down to 'przyc_back').
// This way, independently of its current mouseMode, the jscolor object will replace
// the inline css template placeholders with values for this mode.
//
function makeJscWindowElemsArr() {
    let elementsOfDOM = [];
    elementsOfDOM.push({domNode: dajElemPoId("prawa_menu"),
                        params: ['okno__back_ALL',
                                'bord_okno__colr_ALL',
                                'bord_cienki__pixel_ALL',
                                'bord_gruby__pixel_ALL']});

    elementsOfDOM.push({domNode: dajElemPoId("prz_jscolor"),
                        params: ['przyc__back_IDLE',
                                'przyc__text_IDLE',
                                'przyc__back_HOVR',
                                'przyc__text_HOVR',
                                'przyc__back_ACTV',
                                'przyc__text_ACTV',
                                'bord_cienki__pixel_ALL',
                                'bord_okno__colr_ALL']});

    elementsOfDOM.push({domNode: dajElemPoId("szyba"),
                        params: ['szyba__back_NONE']});

    for (let i in [0,1,2]) {
        let wrsz = document.getElementById('wiersz_' + i); 
        if (wrsz) {
            elementsOfDOM.push({
                        domNode: getFieldOfRow(wrsz, 'nr_zlec_naszego'),
                        params: ['sam__back_IDLE','sam_wybr__back_NONE','sam__back_HOVR','sam_chkb__back_NONE',
                        'bord_tab__colr_ALL','bord_tab__pixel_ALL']});
            elementsOfDOM.push({
                        domNode: getFieldOfRow(wrsz, 'div_ost_odpyt'),
                        params: ['jest_ok__back_NONE','ostrzez__back_NONE','alarm__back_NONE']});
            elementsOfDOM.push({
                        domNode: getFieldOfRow(wrsz, 'div_czas_dojazdu'),
                        params: ['jest_ok__back_NONE','ostrzez__back_NONE','alarm__back_NONE']});
            elementsOfDOM.push({
                        domNode: getFieldOfRow(wrsz, 'div_nowa_wiadom'),
                        params: ['jest_ok__back_NONE','ostrzez__back_NONE','alarm__back_NONE']});
            elementsOfDOM.push({
                        domNode: getFieldOfRow(wrsz, 'div_tel_aktywny'),
                        params: ['jest_ok__back_NONE','ostrzez__back_NONE','alarm__back_NONE']});
        }
    }                
    return elementsOfDOM;
}
//------------------------------------------------------------------------------
function getFieldOfRow(rowElem, className) {
    return rowElem.getElementsByClassName(className)[0];
}
   