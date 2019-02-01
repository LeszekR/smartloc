
function createRadioDiv(THIS) {
    let insets = THIS.insetWidth;
    let padding = THIS.padding;
    let borderWidth = THIS.borderWidth;
    let sliderWidth = THIS.sliderSize;
    let sliderPad = Math.max(THIS.padding, 1.5 * (2 * THIS.pointerBorderWidth + THIS.pointerThickness));
    let width = THIS.width + sliderPad + sliderWidth;
    let height = THIS.height;
    let btnHeight = THIS.buttonHeight + 2 * THIS.insetWidth;

    // radio

    // textfields    

    // buttons
    let btnOk = makeButton(THIS, width, 'prz_radio_ok', 'OK', null);
    setCssParams(btnOk, {'margin-right': px(padding)});
    let btnReset = makeButton(THIS, width, 'prz_radio_reset', 'Reset', null);
    setCssParams(btnReset, {'margin-right': px(padding)});
    let btnRecord = makeButton(THIS, width, 'prz_radio_zapisz', 'Zapisz', null);

    let radioHeight = height;
    let radioDiv = makeDiv('jsc_radio', [],
                            {display: 'block',
                            width: px(width), height: px(radioHeight),
                            padding: 0, 'margin-top': px(padding)});

    let txtsHeight = 2 * btnHeight;
    let txtsDiv = makeDiv('jsc_texts', [],
                            {display: 'block',
                            width: px(width), height: px(txtsHeight),
                            padding: 0, 'margin-top': px(padding)});

    let buttHeight = btnHeight;
    let buttDiv = makeDiv('radio_przyc', [btnOk, btnReset, btnRecord],
                            {display: 'block',
                            width: px(width), height: px(buttHeight),
                            padding: 0, 'margin-top': px(padding)});

    let wrapTop = borderWidth + padding + height; 
    let wrapLeft = borderWidth + padding;
    let wrapHeight = radioHeight + txtsHeight + buttHeight + 3 * padding + 2 * insets;
    let wrapDiv = makeDiv('jsc_mode_chooser', [radioDiv, txtsDiv, buttDiv],
                            {position: 'absolute', display: 'block',
                            top: px(wrapTop), left: px(wrapLeft), 
                            width: px(width), height: px(wrapHeight),
                            padding: 0, 'margin-botom': px(padding),
                            'background-color': 'lightgray'});

    THIS.radioHeight = wrapHeight;
    return wrapDiv;
}

// -----------------------------------------------------------------------------
function px(number) {
    return number + 'px';
}
//
//// -----------------------------------------------------------------------------
//function makeDivHeight(height, fraction) {
//    return Math.round(height * fraction) + 'px';
//}

// -----------------------------------------------------------------------------
function makeDiv(id, elems, cssParams) {
    let d = document.createElement('div');
    d.id = id;
    if (elems)
        for (let i = 0; i < elems.length; i++)
            d.appendChild(elems[i])
    setCssParams(d, cssParams);
    d.style['border-left'] = '1px solid blue';
    return d;
}

// -----------------------------------------------------------------------------
function setCssParams(elem, cssParams) {
    for (let param of Object.keys(cssParams))
        if (cssParams.hasOwnProperty(param))
            elem.style[param] = cssParams[param];
}

// -----------------------------------------------------------------------------
function makeSpan(id, cssParams, txt) {
    var sp = document.createElement('span');
    sp.id = id;
    sp.appendChild(document.createTextNode(txt));
    setCssParams(sp, cssParams);
    return sp;
}

// -----------------------------------------------------------------------------
function makeButton(THIS, width, id, name, onClick) {
    let cssParams;

    // text on button
    cssParams = {
        lineHeight: THIS.buttonHeight + 'px',
        innerHTML: ''
    }
    var inside = makeSpan(id + '_txt', cssParams, name);

    // creating button
    var insetColors = THIS.insetColor.split(/\s+/);
    var outsetColor = insetColors.length < 2 ? insetColors[0] : insetColors[1] + ' ' + insetColors[0] + ' ' + insetColors[0] + ' ' + insetColors[1];
    let buttWidth = Math.round((width - 2 * THIS.padding) / 3) - 2 * THIS.insetWidth - 2 * 15 - 1;
    cssParams = {
        display: 'inline-block',
        padding: '0 15px',
        height: THIS.buttonHeight + 'px',
        width: buttWidth + 'px',
        'min-width': buttWidth + 'px',
        'max-width': buttWidth + 'px',
        border: THIS.insetWidth + 'px solid',
        borderColor: outsetColor,
        color: THIS.buttonColor,
        font: '12px sans-serif',
        textAlign: 'center'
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

