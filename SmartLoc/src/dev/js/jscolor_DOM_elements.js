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
// (e.g. 'przyc__back_idle', 'przyc__back_hovr', 'przyc__back_actv' here has to be 
// cut down to 'przyc_back').
// This way, independently of its current modeGroup, the jscolor object will replace
// the inline css template placeholders with values for this mode.
//
function makeJscWindowElemsArr() {
    let elementsOfDOM = [];
    elementsOfDOM.push({domNode: dajElemPoId("prawa_menu"),
                        params: ['okno__back_alla',
                                'bord_okno__colr_alla',
                                'bord_cienki__pixel_alla',
                                'bord_gruby__pixel_alla']});

    elementsOfDOM.push({domNode: dajElemPoId("prz_jscolor"),
                        params: ['przyc__back_idle',
                                'przyc__text_idle',
                                'przyc__back_hovr',
                                'przyc__text_hovr',
                                'przyc__back_actv',
                                'przyc__text_actv',
                                'bord_cienki__pixel_alla',
                                'bord_okno__colr_alla']});

    elementsOfDOM.push({domNode: dajElemPoId("szyba"),
                        params: ['szyba__back_alla']});

    for (let i in [0,1,2]) {
        let wrsz = document.getElementById('wiersz_' + i); 
        if (wrsz) {
            elementsOfDOM.push({
                        domNode: getFieldOfRow(wrsz, 'nr_zlec_naszego'),
                        params: ['sam__back_idle','sam__back_hovr','sam__back_mrkd','sam__back_chkb',
                        'bord_tab__colr_alla','bord_tab__pixel_alla']});
            elementsOfDOM.push({
                        domNode: getFieldOfRow(wrsz, 'div_ost_odpyt'),
                        params: ['jest_ok__back_good','ostrzez__back_wrng','alarm__back_alrm']});
            elementsOfDOM.push({
                        domNode: getFieldOfRow(wrsz, 'div_czas_dojazdu'),
                        params: ['jest_ok__back_good','ostrzez__back_wrng','alarm__back_alrm']});
            elementsOfDOM.push({
                        domNode: getFieldOfRow(wrsz, 'div_nowa_wiadom'),
                        params: ['jest_ok__back_good','ostrzez__back_wrng','alarm__back_alrm']});
            elementsOfDOM.push({
                        domNode: getFieldOfRow(wrsz, 'div_tel_aktywny'),
                        params: ['jest_ok__back_good','ostrzez__back_wrng','alarm__back_alrm']});
        }
    }                
    return elementsOfDOM;
}
//------------------------------------------------------------------------------
function getFieldOfRow(rowElem, className) {
    return rowElem.getElementsByClassName(className)[0];
}
   