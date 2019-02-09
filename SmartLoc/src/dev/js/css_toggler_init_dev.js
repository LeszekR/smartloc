"use strict"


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

