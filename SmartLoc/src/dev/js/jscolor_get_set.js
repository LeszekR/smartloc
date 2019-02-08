// GETTERS
// =============================================================================
function getMouseMode(THIS) {
    return THIS.cssParams[THIS.cssPlacehold].mouseMode;
}
// -----------------------------------------------------------------------------
function getShowNew(THIS, mouseMode) {
    return THIS.showNew[mouseMode];
}
// -----------------------------------------------------------------------------
function getElementsOfMode(THIS, mouseMode) {
    let cssParam, cssParams = THIS.cssParams;
    let elementsOfMode = {}
    for (let cssPlacehold of Object.keys(cssParams)) {
        if (cssParams.hasOwnProperty(cssPlacehold)) {
            cssParam = cssParams[cssPlacehold];
            if (cssParam.mouseMode === mouseMode || (!cssParam.mouseMode && mouseMode === 'idle')) {
                // only take elements that do not replace css file at their every change
                if (cssParam.inlineParam)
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
function getResetButTxt(THIS) {
    let spans = THIS.radioTextsDiv.getElementsByTagName('span');
    for (let sp of spans)
        if (sp.name === BUT_RESET + '_txt')
            return sp;
}
// -----------------------------------------------------------------------------
function getJsObj(e) {
    let target = e.target || e.srcElement;
    return digJscLinkedInstance(target);
}
// -----------------------------------------------------------------------------
function getCurrValue(THIS, cssPlacehold, showNew) {
    return showNew ? THIS.cssParams[cssPlacehold].newValue : THIS.cssParams[cssPlacehold].oldValue;
}
// -----------------------------------------------------------------------------
function getInlineParam(THIS, cssPlacehold) {
    return THIS.cssParams[cssPlacehold].inlineParam;
}
// -----------------------------------------------------------------------------
// TODO remove this intermiedite function in case we no more try to set inline 
// style with compound inline values, like 'border: 1px solid black;'.
// Presently such cssPlaceholders are excluded from auto-setting element style -
// - they trigger css file replacement at their every edit.
function getInlineValue(THIS, cssPlacehold, showNew) {
//    if (hasSiblings(THIS, cssPlacehold))
//        return makeInlineValue(THIS, cssPlacehold, showNew);
//    else
    return getCurrValue(THIS, cssPlacehold, showNew);
}
// -----------------------------------------------------------------------------
function getGlobPlacehValue(cssPlacehold) {
    let cssPlacehCore = stripCssPlacehold(cssPlacehold);
    return cssPlaceholdGlobArray[cssPlacehCore];
}


// SETTERS
// =============================================================================
function setJscNewValue(THIS, cssPlacehold, newValue) {
    THIS.cssParams[cssPlacehold].newValue = newValue;
}
// -----------------------------------------------------------------------------
function setShowNew(THIS, mouseMode, showNew) {
    THIS.showNew[mouseMode] = showNew;
}
// -----------------------------------------------------------------------------
function setParamEditTxt(THIS, cssPlacehold, newValue) {
    getTextFieldForParam(THIS, cssPlacehold).value = getFirstDigits(newValue);
}
// -----------------------------------------------------------------------------
function clearElementStyle(THIS) {
    THIS.styleElement.style = '';
}
// -----------------------------------------------------------------------------
function setGlobPlaceholdValue(cssPlacehold, newValue) {
    let cssPlacehCore = stripCssPlacehold(cssPlacehold);
    cssPlaceholdGlobArray[cssPlacehCore] = newValue;
}


// TOGGLE BUTTONS
// =============================================================================
function toggleResetBut(THIS, showNew) {
    let butTxtSpan = getResetButTxt(THIS);
    butTxtSpan.innerHTML = (showNew ? "Old look" : "New look");
}


// GET PARENT OR THEIR PROPERTY
// =============================================================================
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


// QUESTIONS
// =============================================================================
function isJscInitiated(THIS) {
    return (THIS.cssParams !== null && THIS.radioTextsDiv !== null)
}
// -----------------------------------------------------------------------------
function hasSiblings(THIS, cssPlacehold) {
    return THIS.cssParams[cssPlacehold].inlineParamPlacehold;
}
