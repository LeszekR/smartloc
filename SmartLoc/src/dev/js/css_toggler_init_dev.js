"use strict"


// make sure globals are initiated
getColorArrAndTemplate(kolorGUI);

// Adding class "jscolor" to all the chosen DOM elements
addJscolorClasses(makeElementArr());

// prepare window 'colors'
resizeDialogColors();
addButColorsActions();


// DIALOG COLORS
// =============================================================================
function addButColorsActions() {
//    let butShowNew = document.getElementById('dev_prz_motyw_pokaz_nowy');
    let butSaveNew = document.getElementById('dev_prz_motyw_zapisz_nowy');
    let butSaveChng = document.getElementById('dev_prz_motyw_zapisz_zmiany');
    let butDelete = document.getElementById('dev_prz_motyw_usun');

//    butShowNew.addEventListener('click', showNewColorTheme);
    butSaveNew.addEventListener('click', saveNewColorTheme);
    butSaveChng.addEventListener('click', saveChngColorTheme);
    butDelete.addEventListener('click', deleteTheme);
}
////------------------------------------------------------------------------------
//function showNewColorTheme() {
//    alert ("showNewColorTheme() not implemented yet..");
//}
//------------------------------------------------------------------------------
function deleteTheme() {
    let themeName = document.getElementById('dev_txt_motyw_nazwa').value;
    let deleteTheme = function () {
        deleteColorTheme(themeName, nowyKolorGUI);
        switchTheme(document.getElementById('theme_2'));
    };
    dialog("Are you sure you want to delete " + themeName + "?",
            true, {type: 'yes-no', actYes: deleteTheme});
}
//------------------------------------------------------------------------------
function saveNewColorTheme() {
    let themeName = getThemeName();
    saveColorTheme(themeName, cssPlaceholdGlobObj);
}
//------------------------------------------------------------------------------
function saveChngColorTheme() {
    let themeName = getThemeName();
    saveColorTheme(themeName, cssPlaceholdGlobObj, nowyKolorGUI);
}
//------------------------------------------------------------------------------
function resizeDialogColors() {
    let dialogColors = document.getElementById('okno_kolory');
    let dialogStyle = getComputedStyle(dialogColors);
    let jedn = parseFloat(dialogStyle.fontSize);
    let height = parseFloat(dialogStyle.height.replace('px', ''));
    let themeSaveHeight = jedn * 3;
    dialogColors.style['height'] = height + themeSaveHeight + 'px';
}
//------------------------------------------------------------------------------
function getThemeName() {
    let name = document.getElementById('dev_txt_motyw_nazwa').value;
    if (name.length < 5) {
        dialog(slownik['theme_name_too_short']);
        exit(1);
    }
    else
        return name;
}
