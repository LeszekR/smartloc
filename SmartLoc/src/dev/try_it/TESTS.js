function createRadioAndTextsDiv_TEST() {
    let testDiv = document.getElementById('testDiv');
    let jscMOCK = jsc_MOCK();
    let cssPlaceholdGlobObjMOCK = cssPlaceholdGlobObj_MOCK();
    let radioDiv = createRadioAndTextsDiv(jscMOCK, cssPlaceholdGlobObjMOCK);
    radioDiv.style.position = 'static';
    testDiv.appendChild(radioDiv);
}

// -----------------------------------------------------------------------------
function makeRadio_TEST() {
    let testDiv = document.getElementById('testDiv');
    let jscMOCK = jsc_MOCK();
    
    let radioName = 'radioTest';
    let Cos = makeRadio(jscMOCK, radioName, 'cos', onColorRadioClick);
    let Nic = makeRadio(jscMOCK, radioName, 'nic', onColorRadioClick);
    let Jeszcze = makeRadio(jscMOCK, radioName, 'jeszcze', onColorRadioClick);

    testDiv.appendChild(Cos);
    testDiv.appendChild(Nic);
    testDiv.appendChild(Jeszcze);   
}

// -----------------------------------------------------------------------------
function makeText_TEST() {
    let testDiv = document.getElementById('testDiv');
    let jscMOCK = jsc_MOCK();
    let cssPlaceholdGlobObjMOCK = cssPlaceholdGlobObj_MOCK();

    let Cos = makeTxt(jscMOCK, cssPlaceholdGlobObjMOCK, 'cos_border', onBorderTxtChange);
    let Nic = makeTxt(jscMOCK, cssPlaceholdGlobObjMOCK, 'nic_border', onBorderTxtChange);
    let Jeszcze = makeTxt(jscMOCK, cssPlaceholdGlobObjMOCK, 'jeszcze_border', onBorderTxtChange);

    testDiv.appendChild(Cos);
    testDiv.appendChild(Nic);
    testDiv.appendChild(Jeszcze);
}

// -----------------------------------------------------------------------------
// -----------------------------------------------------------------------------
// -----------------------------------------------------------------------------
function jsc_MOCK() {
    let width = 260;
    document.getElementById('testDiv').style.width = px(width);
    return {
        buttonHeight: 20,
        padding: 12,
        width: width,
        height: 20,
        insetWidth: 1,
        padding: 12,
        borderWidth: 1,
        sliderSize: 15,
        pointerBorderWidth: 3,
        pointerThickness: 2,
        insetColor: '#BBBBBB',
        cssParams: {
            cos: {
                modeGroup: 'idle',
                inlineParam: 'background-color',
                editingTool: RADIO_TOOL
            },
            nic: {
                modeGroup: 'activ',
                inlineParam: 'background-color',
                editingTool: RADIO_TOOL},
            jeszcze: {
                modeGroup: 'hover',
                inlineParam: 'background-color',
                editingTool: RADIO_TOOL},
            cos__pixel_bord: {
//                modeGroup: 'idle',
                inlineParam: 'border',
                inlineParamPlacehold: 'BORD_SHAPE',
                editingTool: 'textfield'},
            nic__pixel_bord: {
//                modeGroup: 'activ',
                inlineParam: 'border',
                inlineParamPlacehold: 'BORD_SHAPE',
                editingTool: 'textfield'},
            jeszcze__pixel_bord: {
                modeGroup: 'hover',
                inlineParam: 'border',
                inlineParamPlacehold: 'BORD_SHAPE',
                editingTool: 'textfield'},
        }};
}

// -----------------------------------------------------------------------------
function cssPlaceholdGlobObj_MOCK() {
    return {
        cos__pixel_bord: 11,
        nic__pixel_bord: 21,
        jeszcze__pixel_bord: 31
    };
}

// -----------------------------------------------------------------------------
function digJscControlName_TEST() {
    document.getElementById('testDiv')._jscControlName = 'tu_jestem';
    let elem = document.getElementById('digTestBut');
    console.log('Just try it: ' + elem._jscControlName);
    console.log('Just dig it: ' + digJscControlName(elem));
    console.log('Try then dig: ' + (elem._jscControlName || digJscControlName(elem)));
}