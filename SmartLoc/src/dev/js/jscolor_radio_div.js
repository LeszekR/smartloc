

function createRadioDiv(THIS) {
    let elemHeight;
    let width = THIS.width;
    let height = THIS.height;
    let sliderWidth = THIS.sliderSize;
    let sliderPad = Math.max(THIS.padding, 1.5 * (2 * THIS.pointerBorderWidth + THIS.pointerThickness));
    let padding = THIS.padding;
    let insets = THIS.insetWidth;
    let borderWidth = THIS.borderWidth;
    let butHeight = THIS.buttonHeight;
    
    elemHeight = makeDivHeight(height, 0.8);
    let radioDiv = makeDiv('jsc_radio',{position: 'absolute', display: 'block', width: width, height: elemHeight},[]);

    elemHeight = makeDivHeight(height, 0.1);
    let txtsDiv = makeDiv('jsc_texts',{position: 'absolute', display: 'block', width: width, height: elemHeight},[]);

    let btnOk = makeButton(THIS, 'prz_radio_ok', 'OK', null);
    let btnReset = makeButton(THIS, 'prz_radio_reset', 'Reset', null);
    let btnRecord = makeButton(THIS, 'prz_radio_zapisz', 'Zapisz', null);
    let buttDiv = makeDiv('radio_przyc', 
                        {position: 'absolute', display: 'block', width: width, height: butHeight}, 
                        [btnOk, btnReset, btnRecord]);

    let left = borderWidth + padding + width + insets + sliderPad + sliderWidth + padding + insets;
    let wrap = makeDiv('jsc_mode_chooser', 
                        {position: 'absolute', display: 'block', 
                        top: padding + 'px', left: left + 'px', 
                        width: width + 'px', height: height + 'px'}, 
                        [radioDiv, txtsDiv, buttDiv]);

    return wrap;
}

// -----------------------------------------------------------------------------
function makeDivHeight(height, fraction) {
    return Math.round(height * fraction) + 'px';
}

// -----------------------------------------------------------------------------
function makeDiv(id, cssParams, elems) {
    let d = document.createElement('div');
    d.id = id;
    if (elems)
        for (let i = 0; i < elems.length; i++)
            d.appendChild(elems[i])
    setCssParams(d, cssParams);
    d.style['border'] = '2px solid blue';
    return d;
}

// -----------------------------------------------------------------------------
function setCssParams(elem, cssParams){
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
function makeButton(THIS, id, name, onClick) {
    let cssParams;
    
    // text on button
    cssParams = {
        lineHeight : THIS.buttonHeight + 'px',
        innerHTML : ''       
    }
    var inside = makeSpan(id + '_txt', cssParams, name);

    // creating button
    var insetColors = THIS.insetColor.split(/\s+/);
    var outsetColor = insetColors.length < 2 ? insetColors[0] : insetColors[1] + ' ' + insetColors[0] + ' ' + insetColors[0] + ' ' + insetColors[1];
    cssParams = {
        display: 'block',
        position: 'absolute',
        left: THIS.padding + 'px',
        bottom: THIS.padding + 'px',
        padding: '0 15px',
        height: THIS.buttonHeight + 'px',
        border: THIS.insetWidth + 'px solid',
        color: THIS.buttonColor,
        font: '12px sans-serif',
        textAlign: 'center',
        borderColor : outsetColor
    }
    var btn = makeDiv(id, cssParams, inside);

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

