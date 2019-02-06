"use strict";

var cssLinkTemplate;
var cssPlaceholdGlobArray;


// Initialization of globals controlling colors in css
// =============================================================================
// UNCOMMENT AFTER TESTS ********************************************** 
//getColorArrAndTemplate();

// COMMENT AFTER TESTS **********************************************
toggleColorCss('nic', 0);
// ******************************************************************


// Setting global colors
// =============================================================================
function toggleColorCss(cssPlacehold, newValue) {
    setCssValue(cssPlacehold, newValue);
    changeCss("css_kolory", getNewCssFile(getNewCssTxt()));
}

// -----------------------------------------------------------------------------
function setCssValue(cssPlacehold, newValue) {
    cssPlaceholdGlobArray[cssPlacehold] = newValue;
}

// -----------------------------------------------------------------------------
function getNewCssTxt() {
    var cssTx = cssLinkTemplate;
    for (let cssPlacehold of Object.keys(cssPlaceholdGlobArray)) {
        cssTx = cssTx.replace(new RegExp(cssPlacehold, 'g'), cssPlaceholdGlobArray[cssPlacehold]);
    }
    return cssTx;
}

// -----------------------------------------------------------------------------
function getNewCssFile(cssTx) {
    return new Blob([cssTx], {type: 'text/css'});
}

// -----------------------------------------------------------------------------
function changeCss(cssId, newCss) {
    var oldlink = document.getElementById(cssId);

    var newlink = document.createElement("link");
    newlink.setAttribute("id", cssId);
    newlink.setAttribute("rel", "stylesheet");
    newlink.setAttribute("type", "text/css");
    newlink.setAttribute("href", window.URL.createObjectURL(newCss));

    document.getElementsByTagName("head").item(0).replaceChild(newlink, oldlink);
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
    toggleColorCss('okno_backcolor', newColor);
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
    toggleColorCss();
}
