// Callbacks for buttons, radio, textFields
// =============================================================================
const idle_MODE = "idle";
const hover_MODE = "hover";
const activ_MODE = "activ";


// INIT
// =============================================================================
function onJscCreate(jsColr) {
    let paramsList = jsColr.paramsList;

    // check if params hwave been passed properly
    if (!checkError(paramsList))
        return;

    // build cssParams object with all params to control in linked DOM element
    jsColr.cssParams = {};
    let i, cssPlacehold, objParam; //, initcssPlacehold;

    for (i in paramsList) {
        cssPlacehold = paramsList[i];
        objParam = makeParameter();
        initParamValues(cssPlacehold, objParam);
        setParamMousemodeInlineEditool(cssPlacehold, objParam);
        jsColr.cssParams[cssPlacehold] = objParam;
    }

    // create div with jscolor-controls custom made for this UI element
    createRadioAndTextsDiv(jsColr);
}
// -----------------------------------------------------------------------------
function onJscOpen(jsColr) {
    radio = getCheckedRadio(jsColr);
    setJscMode(jsColr, radio.cssPlacehold, true);
}
// -----------------------------------------------------------------------------
function onJscClose(jsColr) {
//    let mouseMode = getMouseMode(jsColr);
//    showStyle(jsColr, mouseMode, false);
}


// SETTING STYLE ACTIONS
// =============================================================================
function onColorRadioClick(e) {
    let radio = e.target || e.srcElement;
    let jsColr = digJscLinkedInstance(radio);
    setJscMode(jsColr, radio.cssPlacehold, true);
}
// -----------------------------------------------------------------------------
function onColorPickerChange(jsColr) {
    let newValue = jsColr.toHEXString(jsColr);
    let cssPlacehold = jsColr.cssPlacehold;
    setValueAndStyle(jsColr, cssPlacehold, newValue);
}
// -----------------------------------------------------------------------------
function onBorderTxtChange(e) {
    let target = e.target || e.srcElement;
    let newValue = changeElemDimen(target);
    if (newValue) {
        let jsColr = digJscLinkedInstance(target);
        let cssPlacehold = target.cssPlacehold;
        let inlineValue = makeFullInlineValue(jsColr, cssPlacehold, newValue);
        setValueAndStyle(jsColr, cssPlacehold, inlineValue);
    }
}


// BUTTONS' ACTIONS
// =============================================================================
function onJscOkClick(e) {
    let jsColr = getJsObj(e);
    let mouseMode = getMouseMode(jsColr);
    elementsArr = getElementsOfMode(jsColr, mouseMode);
    replaceCssFile(elementsArr, true);
}
// -----------------------------------------------------------------------------
function onJscResetClick(e) {
    let jsColr = getJsObj(e);
    let mouseMode = getMouseMode(jsColr);
    let showNew = getShowNew(jsColr, mouseMode);
    showNew = (!showNew);
    setShowNew(jsColr, mouseMode, showNew);
    toggleResetBut(jsColr, showNew);
    showStyle(jsColr, mouseMode, showNew);
}
// -----------------------------------------------------------------------------
function onJscCancel(jsColr) {
    let mouseMode = getMouseMode(jsColr);
    let showNew = getShowNew(jsColr, mouseMode);
    if (!showNew)
        return;
    let elementsArr = getElementsOfMode(jsColr, mouseMode);
    replaceCssFile(elementsArr, true);
    toggleResetBut(jsColr, false);
}
// -----------------------------------------------------------------------------
function onJscSubmitClick() {
    alert('onJscSubmitClick() not implemented yet');
}


// TOOLS
// =============================================================================
function resetValues(jsColr, mouseMode) {
    elems = getElementsOfMode(jsColr, mouseMode);
    for (let cssPlacehold of Object.keys(elems))
        if (elems.hasOwnProperty(cssPlacehold))
            elems[cssPlacehold].newValue = elems[cssPlacehold].oldValue;
}
// -----------------------------------------------------------------------------
function resetIfShould(jsColr, mouseMode) {
    let showNew = getShowNew(jsColr, mouseMode);
    if (!showNew) {
        setShowNew(jsColr, mouseMode, true);
        toggleResetBut(jsColr, true);
        resetValues(jsColr, mouseMode);
    }
}
// -----------------------------------------------------------------------------
function showStyle(jsColr, mouseMode, showNew) {
    elems = getElementsOfMode(jsColr, mouseMode);
    let cssParam, cssPlacehold, inlineValue;
    for (cssPlacehold of Object.keys(elems))
        if (elems.hasOwnProperty(cssPlacehold)) {
            cssParam = elems[cssPlacehold];
            inlineValue = getInlineValue(jsColr, cssPlacehold, showNew);
            setElementStyle(jsColr, cssPlacehold, showNew);
            if (cssParam.editingTool === TEXT_TOOL)
                setParamEditTxt(jsColr, cssPlacehold, getFirstDigits(inlineValue));
        }
}
// -----------------------------------------------------------------------------
function setValueAndStyle(jsColr, cssPlacehold, newValue) {
    let mouseMode = getMouseMode(jsColr);
    let showNew = true;
    resetIfShould(jsColr, mouseMode);
    setJscNewValue(jsColr, cssPlacehold, newValue);
    let inlineValue = getInlineValue(jsColr, cssPlacehold, showNew);
    setPlaceholdGlobValue(cssPlacehold, newValue);
    setElementStyle(jsColr, cssPlacehold, inlineValue);
}
// -----------------------------------------------------------------------------
function changeElemDimen(target) {
    let newValue = getFirstDigits(target.value);
    target.value = newValue;
    if (!newValue)
        return false;
    return newValue;
}


//// (create function);
//function replaceCssFile(elementsArr, showNew) {
//    for (let cssParam of elementsArr) {
//        let newValue = showNew ? cssParam.newValue : cssParam.oldValue;
//        UI.replace(cssParam.cssPlacehold, newValue);
//    }
//    replace css file ….
//}
