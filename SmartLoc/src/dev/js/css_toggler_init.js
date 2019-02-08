"use strict"

 
// Globals controlling colors in css
var cssLinkTemplate;
var cssPlaceholdGlobArray;

// Getting colorArray and cssTemplate from server
getColorArrAndTemplate();
 
// Adding class "jscolor" to all the chosen DOM elements
addJscolorClasses(makeElementArr());

resizeDialogColors();




// DIALOG COLORS
// =============================================================================
function resizeDialogColors() {
    let dialogColors = document.getElementById('okno_kolory');
    let dialogStyle = getComputedStyle(dialogColors);
    let jedn = parseFloat(dialogStyle.fontSize);
    let height = parseFloat(dialogStyle.height.replace('px',''));
    let themeSaveHeight = jedn * 3;
    dialogColors.style['height'] = height + themeSaveHeight + 'px';
}
//parseFloat(getComputedStyle(document.getElementById('okno_kolory')).height.replace('px',''));
