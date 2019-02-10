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
    let i, cssPlacehold, cssParam; //, initcssPlacehold;

    for (i in paramsList) {
        cssPlacehold = paramsList[i];
        cssParam = makeParameter();
        initParamValues(cssPlacehold, cssParam);
        setParamMousemodeInlineEditool(cssPlacehold, cssParam);
        jsColr.cssParams[cssPlacehold] = cssParam;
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
    showStyleForMouseMode(jsColr, mouseMode, showNew);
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
// Called in reaction to change in jscolor picker or texts value
function setValueAndStyle(jsColr, cssPlacehold, newValue) {
    let mouseMode = getMouseMode(jsColr);
    let showNew = true;

    // restore old values if old look is to be activated
    resetIfShould(jsColr, mouseMode);

    // set value of jscolor object
    setJscNewValue(jsColr, cssPlacehold, newValue);

    // record current value in global colorArray
    setGlobPlaceholdValue(cssPlacehold, newValue);

    let cssParam = jsColr.cssParams[cssPlacehold];

    // set current DOM element (jscolor.styleElement) style ...
    if (cssParam.inlineParam) {
        // this must be done AFTER setJscNewValue - it builds from sibling jscolor.cssParams elements
        let inlineValue = getInlineValue(jsColr, cssPlacehold, showNew);
        setElementInlineStyle(jsColr, cssPlacehold, inlineValue);
    }
    // ... or set all DOM elements style via replacing css file
    else
        changeGlobalCss();

}
// -----------------------------------------------------------------------------
// Called on radio-click or view-toggle button click - sets styleElement's whole look
// It only sets inline style with elements that do not replace css file at 
// their every change. 
// (What has been propagated to css file will show anyway.)
function showStyleForMouseMode(jsColr, mouseMode, showNew) {
    // only gathers elements that do not replace css file with every change
    elems = getElementsOfMode(jsColr, mouseMode);
//    let cssParam, cssPlacehold, inlineValue;
    for (let cssPlacehold of Object.keys(elems))
        if (elems.hasOwnProperty(cssPlacehold)) {
            setElementInlineStyle(jsColr, cssPlacehold, showNew);
//            cssParam = elems[cssPlacehold];
//            if (cssParam.inlineParam)
//                setElementInlineStyle(jsColr, cssPlacehold, showNew);
//            else {
//                setGlobPlaceholdValue(cssPlacehold, currValue);
//                changeGlobalCss();
//            }
//            if (elems[cssPlacehold].editingTool === TEXT_TOOL) {
//                inlineValue = getInlineValue(jsColr, cssPlacehold, showNew);
//                setParamEditTxt(jsColr, cssPlacehold, getFirstDigits(inlineValue));
//            }
        }
}
// -----------------------------------------------------------------------------
function setElementInlineStyle(THIS, cssPlacehold, newValue) {
    let inlineParam = getInlineParam(THIS, cssPlacehold);
    THIS.styleElement.style[inlineParam] = getInlineValue(THIS, cssPlacehold, newValue);
}
// -----------------------------------------------------------------------------
function changeElemDimen(target) {
    let newValue = getFirstDigits(target.value);
    target.value = newValue;
    if (!newValue)
        return false;
    return newValue;
}


// MAKE INLINE VALUES
// =============================================================================
function makeFullInlineValue(THIS, cssPlacehold, newValue) {
    let cssParam = THIS.cssParams[cssPlacehold];
    let inlineConst = '';
    if (cssParam.inlineParamConst)
        inlineConst = cssParam.inlineParamConst;
    return newValue + inlineConst;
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
// -----------------------------------------------------------------------------
// Makes compound inline value from values of the cssPlacehold and its siblings.
// Dedicated to borders and possibly other elems that need to combine several 
// css ingredients to build the inline style value.
function makeInlineValue(THIS, cssPlacehold, showNew) {
    let param = THIS.cssParams[cssPlacehold];
    let cssParams = getSiblings(THIS, param);
    let inlineTemplate = param.inlineParamTemplate;

    let sibling, sibInlinePlaceh, newValue;

    for (let sibPlaceh of Object.keys(cssParams)) {
        if (cssParams.hasOwnProperty(sibPlaceh)) {
            sibling = cssParams[sibPlaceh];
            sibInlinePlaceh = sibling.inlineParamPlacehold;
            newValue = getCurrValue(THIS, sibPlaceh, showNew);
            inlineTemplate = inlineTemplate.replace(sibInlinePlaceh, newValue);
        }
    }
    newValue = getCurrValue(THIS, cssPlacehold, showNew);
    return inlineTemplate.replace(param.inlineParamPlacehold, newValue);
}
// -----------------------------------------------------------------------------
function getSiblings(jsColr, cssParam) {
    let cssParams = jsColr.cssParams;
    let paramInlTempl = cssParam.inlineParamTemplate;
    let paramInlParam = cssParam.inlineParam;
    let paramInlPlaceh = cssParam.inlineParamPlacehold;
    let paramInlPlacehArr = paramInlTempl.split(' ');
    let paramInlStrip;

    let siblings = {}, sibling, sibPlaceh, sibInlParam, sibInlPlaceh;

    for (sibInlPlaceh of paramInlPlacehArr) {
        for (sibPlaceh of Object.keys(cssParams)) {

            sibling = cssParams[sibPlaceh];
            // skip myself
            if (sibling === cssParam)
                continue;

            sibInlParam = sibling.inlineParam;
            sibInlPlaceh = sibling.inlineParamPlacehold;

            if (sibInlPlaceh === paramInlPlaceh) {
                // wrong params to jscolor
                if (sibInlParam === paramInlParam)
                    throw 'Error: Incorrect number of siblings passed to Jscolor in setParamMousemodeInlineEditool()';
            }
            else {
                // different role in inline-style but same inline param
                if (paramInlParam === sibInlParam)
                    siblings[sibPlaceh] = sibling;

                // finally add universal params
                else {
                    paramInlStrip = stripCssPlacehold(paramInlParam);
                    if (paramInlStrip !== paramInlParam)
                        if (paramInlStrip === sibInlParam)
                            siblings[sibPlaceh] = sibling;
                }
            }
        }
    }
    return siblings;
}
