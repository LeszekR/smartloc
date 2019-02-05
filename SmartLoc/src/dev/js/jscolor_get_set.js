// -----------------------------------------------------------------------------
function getPlaceholdMouseMode(cssPlacehold) {
    let placehParamType = cssPlacehold.replace(/.*_/g, '');
    if (/activ/.test(placehParamType))
        return 'activ';
    else if (/hover/.test(placehParamType))
        return 'hover';
    else
        return 'idle';
}
// -----------------------------------------------------------------------------
function getMouseMode(THIS) {
    return getPlaceholdMouseMode(THIS.cssPlacehold);
}
// -----------------------------------------------------------------------------
function getShowNew(THIS, mouseMode) {
    return THIS.showNew[mouseMode];
}
// -----------------------------------------------------------------------------
function setShowNew(THIS, mouseMode, showNew) {
    THIS.showNew[mouseMode] = showNew;
}
// -----------------------------------------------------------------------------
function getElementsOfMode(THIS, mouseMode) {
    let cssParam, cssParams = THIS.cssParams;
    let elementsOfMode = {}
    for (let cssPlacehold of Object.keys(cssParams)) {
        if (cssParams.hasOwnProperty(cssPlacehold)) {
            cssParam = cssParams[cssPlacehold];
            if (cssParam.mouseMode === mouseMode || (!cssParam.mouseMode && mouseMode === 'idle')) {
                elementsOfMode[cssPlacehold] = cssParam;
            }
        }
    }
    return elementsOfMode;
}
// -----------------------------------------------------------------------------
function getAllRadios(THIS) {
    let inputsArr = THIS.radioTextsDiv.getElementsByTagName('input');
    let radiosArr = [];
    for (let inp of inputsArr)
        if (inp.type === 'radio')
            radiosArr.push(inp);
    return radiosArr;
}
// -----------------------------------------------------------------------------
function getCheckedRadio(THIS) {
    for (let radio of getAllRadios(THIS))
        if (radio.checked)
            return radio;
    throw "Error: getCheckedRadio() did not find checked radio in jsObject."
    return null;
}
// -----------------------------------------------------------------------------
function getAllTextfields(THIS) {
    let inputsArr = THIS.radioTextsDiv.getElementsByTagName('input');
    let textfieldsArr = [];
    for (let inp of inputsArr)
        if (inp.type === 'text')
            textfieldsArr.push(inp);
    return textfieldsArr;
}
// -----------------------------------------------------------------------------
function getTextFieldForParam(THIS, cssPlacehold) {
    let textsArr = getAllTextfields(THIS);
    for (let textField of textsArr)
        if (textField.cssPlacehold === cssPlacehold)
            return textField;
    throw "Error: getTextfieldForParam() did not find textfield for cssPlacehold: " + cssPlacehold
    return null;
}
// -----------------------------------------------------------------------------
function getResetButTxt(jsColr) {
    let spans = jsColr.radioTextsDiv.getElementsByTagName('span');
    for (let sp of spans)
        if (sp.name === BUT_RESET + '_txt')
            return sp;
}
// -----------------------------------------------------------------------------
function setParamNewValue(THIS, cssPlacehold, newValue) {
    THIS.cssParams[cssPlacehold].newValue = newValue;
}
// -----------------------------------------------------------------------------
function setElementStyle(THIS, cssPlacehold, newValue) {
    let inlineParam = THIS.cssParams[cssPlacehold].inlineParam;
    THIS.styleElement.style[inlineParam] = newValue;
}
// -----------------------------------------------------------------------------
function setParamEditTxt(THIS, cssPlacehold, newValue) {
    getTextFieldForParam(THIS, cssPlacehold).value = getFirstDigits(newValue);
}
// -----------------------------------------------------------------------------
function toggleResetBut(jsColr, showNew) {
    let butTxtSpan = getResetButTxt(jsColr);
    butTxtSpan.innerHTML = (showNew ? "Old look" : "New look");
}
// -----------------------------------------------------------------------------
function digJscControlName(target) {
    let parent = target;
    while (parent) {
        if (parent._jscControlName)
            return parent._jscControlName;
        else
            parent = parent.parentNode;
    }
    return null;
}
// -----------------------------------------------------------------------------
function digJscLinkedInstance(target) {
    let parent = target;
    while (parent) {
        if (parent._jscLinkedInstance)
            return parent._jscLinkedInstance;
        else
            parent = parent.parentNode;
    }
    return null;
}

//}
//// -----------------------------------------------------------------------------
//function getInlineParam(THIS) {
//    return getCssParam(THIS).inlineParam;
//}
//function getRadioMouseMode(THIS, radio) {
//    let radio = getCheckedRadio(THIS);
//    let cssPlacehold = radio.cssPlacehold;
//    return getPlaceholdMouseMode(cssPlacehold);
//}
