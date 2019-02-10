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
    let id = colorCell.id.replace('theme_', '');
    nowyKolorGUI = id;      // does not affect old id, allows for cancel => restoration of prev colour
    replaceCssColors(nowyKolorGUI);

    // for dev only - 'nameEditField' existance means we're in 'dev' mode - 
    // we have jscolor objects in the app.
    let nameEditField = document.getElementById('dev_txt_motyw_nazwa');
    if (nameEditField) {
        resetJscolors();
        nameEditField.value = colorCell.innerHTML;
    }
}
//------------------------------------------------------------------------------
function resetJscolors() {
    let jsColorOwners = document.getElementsByClassName('jscolor');
    let elem, cssParams, cssPlacehold;
    for (elem of jsColorOwners) {
        cssParams = elem._jscLinkedInstance.cssParams;
        if (!cssParams)
            continue;
        elem.style = '';
        for (cssPlacehold of Object.keys(cssParams))
            if (cssParams.hasOwnProperty(cssPlacehold))
                initParamValues(cssPlacehold, cssParams[cssPlacehold]);
    }
}
//------------------------------------------------------------------------------
function replaceCssColors(nowyKolorGUI) {
    // For shortage of dev time here broader function has been used- it may be
    // corrected by replacing it with a new one just pulling new colors and 
    // replacing css file - without touching cssTemplate file.
    getColorArrAndTemplate(nowyKolorGUI);
}


// TESTS
//==============================================================================
function makeThemesTable_TEST() {
    let colorThemesGlobObj_MOCK = {0: 'szary', 2: 'zielony', 3: 'niebieski', 4: 'żółty pyziaty'};
    makeThemesTable(colorThemesGlobObj_MOCK);
}