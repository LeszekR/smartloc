"use strict"


//==============================================================================
function makeThemesTable(colorThemesObj) {
    let themesTabBody = document.getElementById('kolory_lista_body');
    themesTabBody.innerHTML = '';
    let row, themeCell, themeId;
    for (themeId of Object.keys(colorThemesObj))
        if (colorThemesObj.hasOwnProperty(themeId)) {
            themeCell = newNode('td', ['id', 'theme_' + themeId]);
            themeCell.innerHTML = colorThemesObj[themeId];
            row = newNode('tr');
            row.appendChild(themeCell);
            row.addEventListener('click', switchColorTheme);
            themesTabBody.appendChild(row);
        }
}
//------------------------------------------------------------------------------
function switchColorTheme(e) {
    let colorCell = e.target || e.srcElement;
    switchTheme(colorCell);
}
//------------------------------------------------------------------------------
function switchTheme(colorCell) {
    let id = colorCell.id.replace('theme_', '');
    nowyKolorGUI = id;      // does not affect old id, allows for cancel => restoration of prev colour
    replaceCssColors(nowyKolorGUI);

    // for dev only - 'nameEditField' existance means we're in 'dev' mode - 
    // we have jscolor objects in the app.
    if (isDevMode()) {
        resetJscolorsAll();
        getThemeNameEditTxt().value = colorCell.innerHTML;
    }
}
//------------------------------------------------------------------------------
function replaceCssColors(nowyKolorGUI) {
    // For shortage of dev time here broader function has been used- it may be
    // corrected by replacing it with a new one just pulling new colors and 
    // replacing css file - without touching cssTemplate file.
    getColorArrAndTemplate(nowyKolorGUI);
}
//------------------------------------------------------------------------------
function getThemeNameEditTxt() {
    return document.getElementById('dev_txt_motyw_nazwa');
}
//------------------------------------------------------------------------------
function isDevMode() {
    let themeNameEditTxt = getThemeNameEditTxt();
    return (themeNameEditTxt !== undefined) && (themeNameEditTxt !== null);
}

