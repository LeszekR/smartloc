// Callbacks for buttons, radio, textFields
// =============================================================================
const idle_MODE = "idle";
const hover_MODE = "hover";
const activ_MODE = "activ";


// INIT
// =============================================================================
function onJscCreate(jsColr) {
    let paramsList = jsColr.paramsList;

    // check if params have been passed properly - throws error if not
    checkError(paramsList)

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

    // create div with jscolor-controls customised for linked DOM element
    createRadioAndTextsDiv(jsColr);
}
// -----------------------------------------------------------------------------
function onJscOpen(jsColr) {
    radio = getCheckedRadio(jsColr);
    setJscMode(jsColr, radio.cssPlacehold);
}
// -----------------------------------------------------------------------------
function onJscClose(jsColr) {
    clearElementStyle(jsColr);
}


// SETTING STYLE ACTIONS
// =============================================================================
function onColorRadioClick(e) {
    let radio = e.target || e.srcElement;
    let jsColr = digJscLinkedInstance(radio);
    setJscMode(jsColr, radio.cssPlacehold);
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
function onJscOkParamClick(e) {
    let jsColr = getJsObj(e);
    let mouseMode = getMouseMode(jsColr);
    let showNew = getShowNew(jsColr, mouseMode);
    let cssPlacehold = jsColr.cssPlacehold;
    let currValue = getCurrValue(jsColr, cssPlacehold, showNew)
    setGlobPlaceholdValue(cssPlacehold, currValue);
    changeGlobalCss();
}
// -----------------------------------------------------------------------------
function onJscOkAllParamsClick(e) {
    let jsColr = getJsObj(e);
    setGlobAllValues(jsColr);
    changeGlobalCss();
}
// -----------------------------------------------------------------------------
//function onJscCancel(jsColr) {
//    let mouseMode = getMouseMode(jsColr);
//    let showNew = getShowNew(jsColr, mouseMode);
//    if (!showNew)
//        return;
//    let elementsArr = getElementsOfMode(jsColr, mouseMode);
//    replaceCssFile(elementsArr, true);
//    toggleResetBut(jsColr, false);
//}


// TOOLS
// =============================================================================
// Restores old values if they are to be shown in element style
function resetIfShould(jsColr, mouseMode) {
    let showNew = getShowNew(jsColr, mouseMode);
    if (!showNew) {
        setShowNew(jsColr, mouseMode, true);
        toggleResetBut(jsColr, true);
        resetValues(jsColr, mouseMode);
    }
}
// -----------------------------------------------------------------------------
function resetValues(jsColr, mouseMode) {
    elems = getElementsOfMode(jsColr, mouseMode);
    for (let cssPlacehold of Object.keys(elems))
        if (elems.hasOwnProperty(cssPlacehold)) {
//            elems[cssPlacehold].newValue = elems[cssPlacehold].oldValue;
            setJscNewValue(jsColr, cssPlacehold, elems[cssPlacehold].oldValue)
        }
}
// -----------------------------------------------------------------------------
// Called on radio-click or view-toggle button click - sets styleElement's whole look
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
// Called in reaction to change in jscolor picker or texts value
function setValueAndStyle(jsColr, cssPlacehold, newValue) {
    let mouseMode = getMouseMode(jsColr);
    let showNew = true;

    // restore old values if old look is to be activated
    resetIfShould(jsColr, mouseMode);

    // set value of jscolor object
    setJscNewValue(jsColr, cssPlacehold, newValue);

    // this must be done AFTER setJscNewValue - it builds from sibling jscolor.cssParams elements
    let inlineValue = getInlineValue(jsColr, cssPlacehold, showNew);

    // record current value in global colorArray
    setGlobPlaceholdValue(cssPlacehold, newValue);

    // set current DOM element (jscolor.styleElement) style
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
