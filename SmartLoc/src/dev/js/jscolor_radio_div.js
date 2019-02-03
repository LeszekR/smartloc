
const RADIO_TOOL = 'radio';
const TEXT_TOOL = 'textfield';
const CSS_MODE_RADIO = 'cssModeRadio';
const CSS_RADIO_NAME = 'css_radio';


// Radio div creation
// =============================================================================
function createRadioAndTextsDiv(THIS, picker) {
    let insets = THIS.insetWidth;
    let padding = THIS.padding;
    let borderWidth = THIS.borderWidth;
    let sliderWidth = THIS.sliderSize;
    let sliderPad = Math.max(THIS.padding, 1.5 * (2 * THIS.pointerBorderWidth + THIS.pointerThickness));
    let width = THIS.width + sliderPad + sliderWidth;
    let height = THIS.height;
    let btnHeight = THIS.buttonHeight + 2 * THIS.insetWidth;

    // buttons
    let btnOk = makeButton(THIS, 'but_radio_ok', 'OK', onJscOkClick);
    setcssParams(btnOk, {'margin-right': px(padding / 2)});
    let btnToggle = makeButton(THIS, 'but_radio_toggle', 'New look', onJscResetClick);
    setcssParams(btnToggle, {'margin-right': px(padding / 2)});
    let btnRecord = makeButton(THIS, 'but_radio_submit', 'Submit', onJscSubmitClick);

    let radioDiv = makeDiv('jsc_radio', [],
            {display: 'block', width: px(width), padding: 0});

    let textsDiv = makeDiv('jsc_texts', [],
            {display: 'block', width: px(width), padding: 0});

    let buttDiv = makeDiv('radio_przyc', [btnOk, btnToggle, btnRecord],
            {display: 'block', width: px(width), height: px(btnHeight),
                padding: 0, 'margin-top': px(padding)});
            
//    let radioAndTextsHeight = makeRadioAndTexts(THIS, cssColorValues, radioDiv, textsDiv);

    // all-wrapping div
    let wrapTop = borderWidth + padding + height;
    let wrapLeft = borderWidth + padding;
    let wrapHeight = btnHeight + 2 * insets;
    let wrapDiv = makeDiv('jsc_mode_chooser', [radioDiv, textsDiv, buttDiv],
            {position: 'absolute', display: 'block',
                top: px(wrapTop), left: px(wrapLeft),
                width: px(width - 2 * padding), height: px(wrapHeight),
                padding: 0, 'margin-botom': px(padding)});

    THIS.radioAndTextsHeight = wrapHeight + padding;
    picker.radioDiv = radioDiv;
    picker.textsDiv = textsDiv;
    return wrapDiv;
}

// -----------------------------------------------------------------------------
function makeRadioAndTexts(THIS, picker, cssColorValues) {
    let cssParams = THIS.cssParams;
    let radioHeight = 0, textsHeight = 0;
    
    let radioDiv = picker.radioDiv;
    let textsDiv = picker.textsDiv;
    radioDiv.innerHTML = '';
    textsDiv.innerHTML = '';
    
    let shouldSetRadio = true;

    for (let cssPlacehold of Object.keys(cssParams)) {
        if (!cssParams.hasOwnProperty(cssPlacehold))
            continue;
        switch (cssParams[cssPlacehold].editingTool) {
            case RADIO_TOOL:
                let newRadio = makeRadio(THIS, CSS_RADIO_NAME, cssPlacehold, onColorRadioClick, shouldSetRadio);
                shouldSetRadio = false;
                radioDiv.appendChild(newRadio);
                radioHeight += THIS.buttonHeight + 2 * THIS.insetWidth;
                break;
            case 'textfield':
                let newTxt = makeTxt(THIS, cssColorValues, cssPlacehold, onBorderTxtChange);
                textsDiv.appendChild(newTxt);
                textsHeight += THIS.buttonHeight + 2 * THIS.insetWidth;
                break;
        }
    }
    if (radioHeight > 0) {
        radioDiv.style['margin-top'] = px(THIS.padding);
        radioHeight += THIS.padding;
    }
    if (textsHeight > 0){
        textsDiv.style['margin-top'] = px(THIS.padding);
        textsHeight += THIS.padding;
    }
    THIS.radioHeight = radioHeight;
    THIS.textsHeight = textsHeight;
}

// -----------------------------------------------------------------------------
function makeRadio(THIS, radioName, cssPlacehold, onClick, shouldSetRadio) {
    let cssParameter = THIS.cssParams[cssPlacehold];

    // control radio
    let radio = document.createElement('input');
    radio.type = 'radio';
    radio.name = radioName;
    radio.onclick = onClick;
    radio.mouseMode = cssParameter.mouseMode;
    radio.cssPlacehold = cssPlacehold;
    radio.jscParent = THIS;
    radio.checked  = shouldSetRadio;
    setcssParams(radio, {display: 'inline', border: 0,
                        width: px(THIS.buttonHeight * 2), height: px(THIS.buttonHeight / 9 * 7), 
                        margin: 0, 'margin-top': px(THIS.insetWidth), 'margin-right': px(THIS.padding)});

    // text span
    let textspan = makeJscControlSpan(THIS, '', cssParameter, cssPlacehold);
    
    // final div
    let wrap = makeJscControlDiv(THIS, '', [radio, textspan]);
    return wrap;
}

// -----------------------------------------------------------------------------
function makeTxt(THIS, cssColorValues, cssPlacehold, onChange) {
    let cssParameter = THIS.cssParams[cssPlacehold];

    // control text field
    let textField = document.createElement('INPUT');
    textField.type = 'text';
    textField.value = getFirstDigits(cssColorValues[cssPlacehold]);
    textField.onchange = onChange;
    textField.mouseMode = cssParameter.mouseMode;
    textField.cssPlacehold = cssPlacehold;
    textField.jscParent = THIS;
    setcssParams(textField,
            {display: 'inline', 'text-align': 'center', 
                padding: 0, 'border': '1px solid gray',
                width: px(THIS.buttonHeight * 2), 'max-height': px(THIS.buttonHeight - 2),
                'margin-right': px(THIS.padding)});

    // text span
    let textspan = makeJscControlSpan(THIS, '', cssParameter, cssPlacehold);

    // final div
    let wrap = makeJscControlDiv(THIS, '', [textField, textspan]);
    return wrap;
}

// -----------------------------------------------------------------------------
function makeButton(THIS, id, name, onClick) {
    let cssParams;

    // textField on button
    cssParams = {
        lineHeight: THIS.buttonHeight + 'px',
        innerHTML: ''
    }
    var inside = makeSpan(id + '_txt', name, cssParams);

    // creating button
    var insetColors = THIS.insetColor.split(/\s+/);
    var outsetColor = insetColors.length < 2 ? insetColors[0] : insetColors[1] + ' ' + insetColors[0] + ' ' + insetColors[0] + ' ' + insetColors[1];
    let buttWidth = Math.round((THIS.width - THIS.padding) / 3) - 2 * THIS.insetWidth - 2 * 5 - 1;
    cssParams = {
        display: 'inline-block',
        padding: '0 5px',
        height: THIS.buttonHeight + 'px',
        width: buttWidth + 'px',
        'min-width': buttWidth + 'px',
        'max-width': buttWidth + 'px',
        border: THIS.insetWidth + 'px solid',
        borderColor: outsetColor,
        color: THIS.buttonColor,
        font: '12px sans-serif',
        'text-align': 'center'
    }
    var btn = makeDiv(id, [inside], cssParams);

    // cursor over the button
    try {
        btn.style.cursor = 'pointer';
    }
    catch (eOldIE) {
        btn.style.cursor = 'hand';
    }

    // action calllback
    btn.jscParent = THIS;
    btn.onmousedown = onClick;

    return btn;
}


// Tools
// =============================================================================
function makeDiv(id, elems, cssParams) {
    let d = document.createElement('div');
    d.id = id;
    setcssParams(d, cssParams);
    if (elems)
        for (let i = 0; i < elems.length; i++)
            d.appendChild(elems[i])
    return d;
}
// -----------------------------------------------------------------------------
function setcssParams(elem, cssParams) {
    for (let param of Object.keys(cssParams))
        if (cssParams.hasOwnProperty(param))
            elem.style[param] = cssParams[param];
}
// -----------------------------------------------------------------------------
function makeJscControlDiv(THIS, id, elems) {
    return makeDiv(id, elems, {display: 'block',
                                width: px(THIS.width), height: px(THIS.buttonHeight - 1),
                                padding: 0, 'padding-bottom': px(THIS.insetWidth), 'padding-top': px(THIS.insetWidth), 
                                'border-bottom': '1px solid gray'});
}
// -----------------------------------------------------------------------------
function makeJscControlSpan(THIS, id, cssParameter, cssPlacehold) {
    let cssPlaceholdShort = cssPlacehold.replace(/_[^_]*$/, '');
    let mouseMode = cssParameter.mouseMode;
    let cssModeTx = (mouseMode === 'idle' || mouseMode === '') ? '' : ' : ' + cssParameter.mouseMode;
    return makeSpan(id, cssPlaceholdShort + cssModeTx, {display: 'inline', width: px(THIS.width), height: px(THIS.buttonHeight)});
}
// -----------------------------------------------------------------------------
function makeSpan(id, txt, cssParams) {
    var sp = document.createElement('span');
    setcssParams(sp, cssParams);
    sp.id = id;
    sp.appendChild(document.createTextNode(txt));
    return sp;
}
// -----------------------------------------------------------------------------
function getFirstDigits(tx) {
    return /([0-9]+)(.*)/.exec(tx)[1];
}
// -----------------------------------------------------------------------------
function px(number) {
    return number + 'px';
}


