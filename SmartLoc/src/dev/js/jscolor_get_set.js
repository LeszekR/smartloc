// TESTED
function getPlaceholdMouseMode(cssPlacehold) {
    let placehParamType = cssPlacehold.replace(/.*_/g, '');
    if (/activ/.test(placehParamType))
        return 'activ';
    else if (/hover/.test(placehParamType))
        return 'hover';
    else
        return 'idle';
}
// TESTED
function getMouseMode(THIS) {
    return getPlaceholdMouseMode(THIS.cssPlacehold);
}
// TESTED
function getShowNew(THIS, mouseMode) {
    return THIS.showNew[mouseMode];
}
// TESTED
function setShowNew(THIS, mouseMode, showNew) {
    THIS.showNew[mouseMode] = showNew;
}
// TESTED
function getStyleElement(THIS) {
    return THIS.styleElement;
}
// TESTED
function getCssParam(THIS) {
    return THIS.cssParams[THIS.cssPlacehold];
}
// TESTED
function getInlineParam(THIS) {
    return getCssParam(THIS).inlineParam;
}
// TESTED
function getElementsOfMode(THIS, mouseMode) {
    let elementsOfMode = [], cssParam, cssParams = THIS.cssParams;
    for (let cssPlacehold of Object.keys(cssParams)) {
        if (cssParams.hasOwnProperty(cssPlacehold)) {
            cssParam = cssParams[cssPlacehold];
            if (cssParam.mouseMode === mouseMode || (!cssParam.mouseMode && mouseMode === 'idle'))
                elementsOfMode.push(cssParam);
        }
    }
    return elementsOfMode;
}
// TESTED
function getAllRadios(THIS) {
    let inputsArr = THIS.radioTextsDiv.getElementsByTagName('input');
    let radiosArr = [];
    for (let inp of inputsArr)
        if (inp.type === 'radio')
            radiosArr.push(inp);
    return radiosArr;
}
// TESTED
function getCheckedRadio(THIS) {
    for (let radio of getAllRadios(THIS))
        if (radio.checked)
            return radio;
    throw "Error: getCheckedRadio() did not find checked radio in jsObject."
    return null;
}
// TESTED
function toggleResetBut(showNew) {
    let butTxtSpan = document.getElementById('but_radio_toggle_txt');
    butTxtSpan.innerHTML = (showNew ? "Old look" : "New look");
}
// TESTED
function setNewValue(THIS, cssPlacehold, newValue) {
    THIS.cssParams[cssPlacehold].newValue = newValue;
}

function setElementStyle(THIS, cssPlacehold, newValue) {
    let inlineParam = THIS.cssParams[cssPlacehold].inlineParam;
    THIS.styleElement.style[inlineParam] = newValue;
}
function setElemTxtField(elem, newValue) {
    elem.txtField.value = valueOf(newValue);
}

//function getRadioMouseMode(THIS, radio) {
//    let radio = getCheckedRadio(THIS);
//    let cssPlacehold = radio.cssPlacehold;
//    return getPlaceholdMouseMode(cssPlacehold);
//}
