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
    getColorArrAndTemplate(nowyKolorGUI);

    // for dev only
    let nameEditField = document.getElementById('dev_txt_motyw_nazwa');
    if (nameEditField) colorCell
        nameEditField.value = colorCell.innerHTML;
}


// TESTS
//==============================================================================
function makeThemesTable_TEST() {
    let colorThemesGlobObj_MOCK = {0: 'szary', 2: 'zielony', 3: 'niebieski', 4: 'żółty pyziaty'};
    makeThemesTable(colorThemesGlobObj_MOCK);
}