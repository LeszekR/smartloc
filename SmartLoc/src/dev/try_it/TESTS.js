function createRadioAndTextsDiv_TEST() {
    let testDiv = document.getElementById('testDiv');
    let jscMOCK = jsc_MOCK();
    let cssPlaceholdGlobArrayMOCK = cssPlaceholdGlobArray_MOCK();
    let radioDiv = createRadioAndTextsDiv(jscMOCK, cssPlaceholdGlobArrayMOCK);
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
    let cssPlaceholdGlobArrayMOCK = cssPlaceholdGlobArray_MOCK();

    let Cos = makeTxt(jscMOCK, cssPlaceholdGlobArrayMOCK, 'cos_border', onBorderTxtChange);
    let Nic = makeTxt(jscMOCK, cssPlaceholdGlobArrayMOCK, 'nic_border', onBorderTxtChange);
    let Jeszcze = makeTxt(jscMOCK, cssPlaceholdGlobArrayMOCK, 'jeszcze_border', onBorderTxtChange);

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
                mouseMode: 'idle',
                inlineParam: 'background-color',
                editingTool: RADIO_TOOL
            },
            nic: {
                mouseMode: 'activ',
                inlineParam: 'background-color',
                editingTool: RADIO_TOOL},
            jeszcze: {
                mouseMode: 'hover',
                inlineParam: 'background-color',
                editingTool: RADIO_TOOL},
            cos_bordpixel: {
//                mouseMode: 'idle',
                inlineParam: 'border',
                inlineParamPlacehold: 'BORD_SHAPE',
                editingTool: 'textfield'},
            nic_bordpixel: {
//                mouseMode: 'activ',
                inlineParam: 'border',
                inlineParamPlacehold: 'BORD_SHAPE',
                editingTool: 'textfield'},
            jeszcze_bordpixel: {
                mouseMode: 'hover',
                inlineParam: 'border',
                inlineParamPlacehold: 'BORD_SHAPE',
                editingTool: 'textfield'},
        }};
}

// -----------------------------------------------------------------------------
function cssPlaceholdGlobArray_MOCK() {
    return {
        cos_bordpixel: 11,
        nic_bordpixel: 21,
        jeszcze_bordpixel: 31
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