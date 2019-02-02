function createRadioAndTextsDiv_TEST() {
    let testDiv = document.getElementById('testDiv');
    let jscMOCK = jsc_MOCK();
    let cssColorValuesMOCK = cssColorValues_MOCK();
    let radioDiv = createRadioAndTextsDiv(jscMOCK, cssColorValuesMOCK);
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
    let cssColorValuesMOCK = cssColorValues_MOCK();

    let Cos = makeTxt(jscMOCK, cssColorValuesMOCK, 'cos_border', onBorderTxtChange);
    let Nic = makeTxt(jscMOCK, cssColorValuesMOCK, 'nic_border', onBorderTxtChange);
    let Jeszcze = makeTxt(jscMOCK, cssColorValuesMOCK, 'jeszcze_border', onBorderTxtChange);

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
                cssMode: 'idle',
                inlineParam: 'background-color',
                editingTool: RADIO_TOOL
            },
            nic: {
                cssMode: 'activ',
                inlineParam: 'background-color',
                editingTool: RADIO_TOOL},
            jeszcze: {
                cssMode: 'hover',
                inlineParam: 'background-color',
                editingTool: RADIO_TOOL},
            cos_bordpixel: {
//                cssMode: 'idle',
                inlineParam: 'border',
                inlineParamIdx: 'BORD_SHAPE',
                editingTool: 'textfield'},
            nic_bordpixel: {
//                cssMode: 'activ',
                inlineParam: 'border',
                inlineParamIdx: 'BORD_SHAPE',
                editingTool: 'textfield'},
            jeszcze_bordpixel: {
                cssMode: 'hover',
                inlineParam: 'border',
                inlineParamIdx: 'BORD_SHAPE',
                editingTool: 'textfield'},
        }};
}

// -----------------------------------------------------------------------------
function cssColorValues_MOCK() {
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