
const RADIO_TOOL = 'radio';
const TEXT_TOOL = 'textfield';
const CSS_MODE_RADIO = 'cssModeRadio';
const CSS_RADIO_NAME = 'css_radio';
const BUT_RESET = 'but_radio_toggle';


// Radio div creation
// =============================================================================
function createRadioAndTextsDiv(THIS) {
    let padding = THIS.padding;
    let borderWidth = THIS.borderWidth;
    let sliderWidth = THIS.sliderSize;
    let sliderPad = Math.max(THIS.padding, 1.5 * (2 * THIS.pointerBorderWidth + THIS.pointerThickness));
    let width = THIS.width + sliderPad + sliderWidth;
    let height = THIS.height;
    let btnHeight = THIS.buttonHeight + 2 * THIS.insetWidth;

    // buttons
    let btnToggle = makeButton(THIS, BUT_RESET, 'New look', onJscResetClick);
    setcssParams(btnToggle, {'margin-right': px(padding / 2)});
    let btnOkOne = makeButton(THIS, 'but_radio_sperad_one', 'Spread', onJscOkParamClick);
    setcssParams(btnOkOne, {'margin-right': px(padding / 2)});
    let btnOkAll = makeButton(THIS, 'but_radio_spread_all', 'Spread all', onJscOkAllParamsClick);

    let radioDiv = makeDiv('jsc_radio', [],
            {display: 'block', width: px(width), padding: 0});

    let textsDiv = makeDiv('jsc_texts', [],
            {display: 'block', width: px(width), padding: 0});

    let buttDiv = makeDiv('radio_przyc', [btnToggle, btnOkOne, btnOkAll],
            {display: 'block', width: px(width), height: px(btnHeight),
                padding: 0, 'margin-top': px(padding)});

    let radioTextsHeight = makeRadioAndTexts(THIS, radioDiv, textsDiv, cssPlaceholdGlobObj);

    // all-wrapping div
    let wrapTop = borderWidth + padding + height;
    let wrapLeft = borderWidth + padding;
    let wrapHeight = radioTextsHeight + btnHeight + padding;
    let wrapDiv = makeDiv('jsc_mode_chooser', [radioDiv, textsDiv, buttDiv],
            {position: 'absolute', display: 'block',
                top: px(wrapTop), left: px(wrapLeft),
                width: px(width), height: px(wrapHeight),
                padding: 0, 'margin-botom': px(padding)});

    wrapDiv._jscLinkedInstance = THIS;
    wrapDiv._jscControlName = CSS_MODE_RADIO;
    THIS.radioTextsDiv = wrapDiv;
    THIS.radioTextsHeight = wrapHeight;
}

// -----------------------------------------------------------------------------
function makeRadioAndTexts(THIS, radioDiv, textsDiv, cssPlaceholdGlobObj) {
    let cssParams = THIS.cssParams;
    let radioHeight = 0, textsHeight = 0;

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
                let newTxt = makeTxt(THIS, cssPlaceholdGlobObj, cssPlacehold, onBorderTxtChange);
                textsDiv.appendChild(newTxt);
                textsHeight += THIS.buttonHeight + 2 * THIS.insetWidth;
                break;
        }
    }
    if (radioHeight > 0) {
        radioDiv.style['margin-top'] = px(THIS.padding);
        radioHeight += THIS.padding;
    }
    if (textsHeight > 0) {
        textsDiv.style['margin-top'] = px(THIS.padding);
        textsHeight += THIS.padding;
    }
    return radioHeight + textsHeight;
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
    radio.checked = shouldSetRadio;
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
function makeTxt(THIS, cssPlaceholdGlobObj, cssPlacehold, onChange) {
    let cssParameter = THIS.cssParams[cssPlacehold];

    // control text field
    let textField = document.createElement('INPUT');
    textField.type = 'text';
    textField.value = getFirstDigits(getGlobPlacehValue(cssPlacehold));
    textField.onchange = onChange;
    textField.mouseMode = cssParameter.mouseMode;
    textField.cssPlacehold = cssPlacehold;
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
function makeButton(THIS, id, text, onClick) {
    let cssParams;

    // textField on button
    cssParams = {
        lineHeight: THIS.buttonHeight + 'px',
        innerHTML: ''
    }
    var inside = makeSpan(id + '_txt', text, cssParams);

    // creating button
    var insetColors = THIS.insetColor.split(/\s+/);
    var outsetColor = insetColors.length < 2 ? insetColors[0] : insetColors[1] + ' ' + insetColors[0] + ' ' + insetColors[0] + ' ' + insetColors[1];
    let buttWidth = Math.round((THIS.width - THIS.padding) / 3) - 2 * THIS.insetWidth - 2 * 5 - 1;
    cssParams = {
        display: 'inline-block',
        padding: '0 5px',
        height: THIS.buttonHeight + 'px',
        width: buttWidth + 'px',
//        'min-width': buttWidth + 'px',
//        'max-width': buttWidth + 'px',
        'max-width': THIS.width + 'px',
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
    btn.onmousedown = onClick;

    return btn;
}


// Tools
// =============================================================================
function makeDiv(name, elems, cssParams) {
    let d = document.createElement('div');
    d.name = name;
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
    let cssPlaceholdShort = makeTxtForRadio(cssPlacehold);
    let mouseMode = cssParameter.mouseMode;
    let cssModeTx = (mouseMode === 'idle' || mouseMode === '') ? '' : ' : ' + cssParameter.mouseMode;
    return makeSpan(id, cssPlaceholdShort + cssModeTx, {display: 'inline', width: px(THIS.width), height: px(THIS.buttonHeight)});
}
// -----------------------------------------------------------------------------
function makeTxtForRadio(cssPlacehold) {
//    let nameParts = cssPlacehold.split('_');
//    let cssPlaceholdShort = cssPlacehold.replace(/_[^_]*$/, '');
    let cssPlaceholdName = cssPlacehold.replace(/__.*/, '');
    let cssPlaceholdBaseMode = cssPlacehold.replace(/.*__/, '');
    let nameParts = cssPlaceholdName.split('_');
    if (nameParts.length > 2)
        return cssPlaceholdName;
    else
//        return cssPlaceholdName + '_' + nameParts[nameParts.length - 1].substr(0, 4);
        return cssPlaceholdName + '_' + cssPlaceholdBaseMode.split('_')[0];
}
// -----------------------------------------------------------------------------
function makeSpan(name, text, cssParams) {
    var sp = document.createElement('span');
    setcssParams(sp, cssParams);
    sp.name = name;
    sp.appendChild(document.createTextNode(text));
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
