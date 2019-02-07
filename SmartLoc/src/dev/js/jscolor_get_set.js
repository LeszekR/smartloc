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
function getInlineValue(THIS, cssPlacehold, showNew) {
    if (hasSiblings(THIS, cssPlacehold))
        return makeInlineValue(THIS, cssPlacehold, showNew);
    else
        return getCurrValue(THIS, cssPlacehold, showNew);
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
function setElementStyle(THIS, cssPlacehold, newValue) {
    let inlineParam = getInlineParam(THIS, cssPlacehold);
    THIS.styleElement.style[inlineParam] = getInlineValue(THIS, cssPlacehold, newValue);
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
    cssPlaceholdGlobArray[cssPlacehold] = newValue;
}
// -----------------------------------------------------------------------------
function setGlobAllValues(THIS) {
    let cssParams = THIS.cssParams;
    let cssPlacehold, showNew, mouseMode, currValue;
    for (cssPlacehold of Object.keys(cssParams)) {
        if (cssParams.hasOwnProperty(cssPlacehold)) {
            mouseMode = cssParams[cssPlacehold].mouseMode;
            showNew = getShowNew(THIS, mouseMode);
            currValue = getCurrValue(THIS, cssPlacehold, showNew);
            setGlobPlaceholdValue(cssPlacehold, currValue);
        }
    }
}


// MAKE SPECIAL THINGS
// =============================================================================
// Makes compound inline value from values of the cssPlacehold and its siblings.
// Dedicated to borders and possibly other elems that need to combine several 
// css ingredients to build the inline style value.
function makeInlineValue(THIS, cssPlacehold, showNew) {
    let cssParams = THIS.cssParams;
    let param = cssParams[cssPlacehold];

    let inlineParam = param.inlineParam;
    let inlineTemplate = param.inlineParamTemplate;
    let inlineAllPlaceholds = param.inlineParamPlacehold + ',';

    let sibling, sibInlinePlaceh, nSiblings = 0, rgx, newValue;
    let shouldNSiblings = inlineTemplate.split(' ').length - 1;

    for (let sibPlaceh of Object.keys(cssParams)) {
        if (sibPlaceh === cssPlacehold)
            continue;
        else if (cssParams.hasOwnProperty(sibPlaceh)) {
            sibling = cssParams[sibPlaceh];

            if (sibling.inlineParam === inlineParam) {
                sibInlinePlaceh = sibling.inlineParamPlacehold;

                rgx = / + sibInlinePlaceh + /;
                if (rgx.test(inlineAllPlaceholds)) {
                    throw 'Error: More than one inlineParamPlacehold "' + sibInlinePlaceh +
                            '" passed to Jscolor in setParamMousemodeInlineEditool() for "' + cssPlacehold + '".';
                }
                else {
                    newValue = getCurrValue(THIS, sibPlaceh, showNew);
                    inlineTemplate = inlineTemplate.replace(sibInlinePlaceh, newValue);
                    inlineAllPlaceholds += sibInlinePlaceh + ',';
                }
                nSiblings++;
            }
        }
    }

    if (nSiblings !== shouldNSiblings)
        throw 'Error: Incorrect number of siblings passed to Jscolor in setParamMousemodeInlineEditool() for ' + cssPlacehold + '".';
    else {
        newValue = getCurrValue(THIS, cssPlacehold, showNew);
        return inlineTemplate.replace(param.inlineParamPlacehold, newValue);
    }
}
// -----------------------------------------------------------------------------
function makeFullInlineValue(THIS, cssPlacehold, newValue) {
    let cssParam = THIS.cssParams[cssPlacehold];
    let inlineConst = '';
    if (cssParam.inlineParamConst)
        inlineConst = cssParam.inlineParamConst;
    return newValue + inlineConst;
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
