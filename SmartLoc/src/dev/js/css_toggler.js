"use strict";


var cssLinkTemplate;
var cssPlaceholdGlobArray;


// Initialization of globals controlling colors in css
// =============================================================================
// UNCOMMENT AFTER TESTS ********************************************** 
//getColorArrAndTemplate();

// COMMENT AFTER TESTS **********************************************
changeGlobalCss();
// ******************************************************************


// Setting global colors
// =============================================================================
function changeGlobalCss() {
    let cssLinkId = "css_kolory";
    let newCssTxt = makeNewCssTxt(cssPlaceholdGlobArray, cssLinkTemplate);
    let cssFileTxt = makeNewCssFile(newCssTxt);
    replaceCssFile(cssLinkId, cssFileTxt);
}
// -----------------------------------------------------------------------------
function replaceCssFile(cssLinkId, cssFileTxt) {
    let oldlink = document.getElementById(cssLinkId);

    let newlink = document.createElement("link");
    newlink.setAttribute("id", cssLinkId);
    newlink.setAttribute("rel", "stylesheet");
    newlink.setAttribute("type", "text/css");
    newlink.setAttribute("href", window.URL.createObjectURL(cssFileTxt));

    document.getElementsByTagName("head").item(0).replaceChild(newlink, oldlink);
}
// -----------------------------------------------------------------------------
function makeNewCssTxt(cssValuesArr, cssTx) {
    for (let cssPlacehold of Object.keys(cssValuesArr)) {
        cssTx = cssTx.replace(new RegExp(cssPlacehold, 'g'), cssPlaceholdGlobArray[cssPlacehold]);
    }
    return cssTx;
}
// -----------------------------------------------------------------------------
function makeNewCssFile(cssTx) {
    return new Blob([cssTx], {type: 'text/css'});
}
// -----------------------------------------------------------------------------
function setCssValue(cssPlacehold, newValue) {
    cssPlaceholdGlobArray[cssPlacehold] = newValue;
}


// Getting linkTemplate & colorValues from the server (from DB)
// =============================================================================
function getColorArrAndTemplate() {
    ajaxGet(setColorArrAndTemplate, '/dev/php/colour_picker.php', true);
}
function setColorArrAndTemplate(json) {
    if (!sprawdzBlad(json))
        return;
    let colorArrTempl = JSON.parse(json).colorArrayAndTemplate;
    cssPlaceholdGlobArray = colorArrTempl.colorArray;
    cssLinkTemplate = colorArrTempl.colorCssTemplate;
}



// TESTY
// =============================================================================
var changeN = 0;
function TEST_setOneColor() {
    let newColor;
    switch (changeN % 3) {
        case 0:
            newColor = "yellow";
            break;
        case 1:
            newColor = "blue";
            break;
        case 2:
            newColor = "green";
            break;
    }
    changeN += 1;
    setCssValue('okno_backcolor', newColor);
//    changeGlobalCss("css_kolory", getNewCssFile(getNewCssTxt()));
    changeGlobalCss();
}
function saveColorTemplate() {
    localStorage.cssTemplate = "div {\n\
                                    background: backCol; \n\
                                    width: rectWidth; \n\
                                    height: rectHeight;\n\
                                }"
}
function TEST_setNewAll() {
    getColorArrAndTemplate();

    setCssValue('backCol', 'yellow');
    setCssValue('rectWidth', '400px');
    setCssValue('rectHeight', '200px');
    changeGlobalCss("css_kolory", makeNewCssFile(makeNewCssTxt()));
}
