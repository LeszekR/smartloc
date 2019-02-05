const idle_MODE = "idle";
const hover_MODE = "hover";
const activ_MODE = "activ";


// Callbacks for buttons, radio, textFields
// =============================================================================
function onJscCreate(jsColr) {
    //*************************************************************
    console.log('START onJscCreate(jsColr)');
    //*************************************************************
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
    // set initial color, inlineParam and mode
    cssPlacehold = jsColr.paramsList[0];
    setJscMode(jsColr, cssPlacehold, false);
}

// -----------------------------------------------------------------------------
function onJscOpen(jsColr) {
    radio = getCheckedRadio(jsColr);
    setJscMode(jsColr, radio.cssPlacehold, true);
}

// -----------------------------------------------------------------------------
function onJscClose(jsColr) {
    let mouseMode = getMouseMode(jsColr);
//    showStyle(jsColr, mouseMode, false);
}

// -----------------------------------------------------------------------------
function onChangeColor(jsColr) {
    let newValue = jsColr.toHEXString(jsColr);
    let cssPlacehold = jsColr.cssPlacehold;
    setValueAndStyle(jsColr, cssPlacehold, newValue);
}

// -----------------------------------------------------------------------------
function onColorRadioClick(e) {
    let radio = e.target || e.srcElement;
    let jsColr = digJscLinkedInstance(radio);
    setJscMode(jsColr, radio.cssPlacehold, true);
}

// -----------------------------------------------------------------------------
function onBorderTxtChange(e) {
    let target = e.target || e.srcElement;
    alert(target.mouseMode + '\n' + target.cssPlacehold + '\n' + target.value + 'px');
}

// -----------------------------------------------------------------------------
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

// 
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
    let cssParam;
    for (let cssPlacehold of Object.keys(elems))
        if (elems.hasOwnProperty(cssPlacehold)) {
            cssParam = elems[cssPlacehold];
            let newValue = showNew ? cssParam.newValue : cssParam.oldValue;
            setElementStyle(jsColr, cssPlacehold, newValue);
            if (cssParam.editingTool === TEXT_TOOL)
                setParamEditTxt(jsColr, cssPlacehold, newValue);
        }
}

// -----------------------------------------------------------------------------
function setValueAndStyle(jsColr, cssPlacehold, newValue) {
    let mouseMode = getMouseMode(jsColr);
    resetIfShould(jsColr, mouseMode);
    setParamNewValue(jsColr, cssPlacehold, newValue);
    setElementStyle(jsColr, cssPlacehold, newValue);
//    setPlaceholdValue()
}

// create function
function changeElemDimen(jsColr, target) {
    let newValue = getFirstDigits(target.value);
    target.value = newValue;
    if (!newValue)
        return;
    let cssPlacehold = target.cssPlacehold;
    setValueAndStyle(jsColr, cssPlacehold, newValue);
}

function getJsObj(e) {
    let target = e.target || e.srcElement;
    return digJscLinkedInstance(target);
}


//// (create function);
//function replaceCssFile(elementsArr, showNew) {
//    for (let cssParam of elementsArr) {
//        let newValue = showNew ? cssParam.newValue : cssParam.oldValue;
//        UI.replace(cssParam.cssPlacehold, newValue);
//    }
//    replace css file ….
//}
