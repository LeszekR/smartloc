"use strict";
 
 
// Adding class "jscolor" to all the chosen DOM elements
// =============================================================================
// UNCOMMENT AFTER TESTS ********************************************** 
//addJscolorClasses(makeElementArr());

// COMMENT AFTER TESTS **********************************************
addJscolorClasses(makeElementArr_TEST());
// ******************************************************************

 
// =============================================================================
// jscolor takes all class parameters as string from DOM element's class list.
// Then it creates new jscolor object to which it adds fields retrieving them from the string.
// Finally it replaces the whole 'jscolor' class name and its parameters in the 
// DOM element's class list with  just 'jscolor-active' class leaving the 
// DOM element clean for browser to render.
//
// inlineCss: all placeholders used in '0010_kolory.css' here have to be stripped 
// of their final part of type: 'color', 'hover', activ'.
// (e.g. 'przyc_backcolor', 'przyc_backhover', 'przyc_backactiv' here has to be 
// cut down to 'przyc_back').
// This way, independently of its current mouseMode, the jscolor object will replace
// the inline css template placeholders with values for this mode.
//
function makeElementArr() {
    let elementsOfDOM = [];
    
    elementsOfDOM.push({id: "prawa_menu",
                        params: ['okno_backcolor',
                                'bord_okno_bordcolor',
                                'bord_bord_cienki_bordpixel',
                                'bord_gruby_bordpixel']});

    elementsOfDOM.push({id: "prz_jscolor",
                        params: ['przyc_backcolor',
                                'przyc_textcolor',
                                'przyc_backhover',
                                'przyc_texthover',
                                'przyc_backactiv',
                                'przyc_textactiv',
                                'bord_bord_cienki_bordpixel',
                                'bord_okno_bordcolor']});
    return elementsOfDOM;
}
   