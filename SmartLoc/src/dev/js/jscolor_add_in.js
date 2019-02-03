"use strict"


const BORD_SHAPE = 'BORD-SHAPE';
const BORD_COLOR = 'BORD-COLOR';


// Add-in for jscolor
// =============================================================================
function setTextColor(jsColr) {
    let newColor = jsColr.toHEXString();
    jsColr.styleElement.style[jsColr.inlineParam] = newColor;
    jsColr.cssParams[jsColr.cssPlacehold].newValue = newColor;
//    toggleColorCss(jsCol.cssPlacehold, newColor);
}

// -----------------------------------------------------------------------------
function jscolorOnCreate(jsColr) {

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
        setParamInlineAndRole(cssPlacehold, objParam);
        jsColr.cssParams[cssPlacehold] = objParam;
    }

    // set initial color, inlineParam and mode
    setCurrentParams(jsColr, paramsList[0], 'idle');


    // TU PRERWAŁEM
    //4.	create radio    
}

// -----------------------------------------------------------------------------
function makeParameter(inlineParam, newVal) {
//function makeParameter() {
    return {
        cssMode: '',
        inlineParam: inlineParam,
        inlineParamIdx: '',
        editingTool: '',
        newValue: newVal,
        oldValue:  newVal
    };
}

// -----------------------------------------------------------------------------
function makeBorderParam(inlineParam) {
    return makeParameter(inlineParam, BORD_SHAPE + ' ' + BORD_COLOR);
}

// -----------------------------------------------------------------------------
//function setCurrentParams(jsColr, cssPlacehold, cssMode) {
function setCurrentParams(jsColr, cssPlacehold) {
    let param = jsColr.cssParams[cssPlacehold];
    jsColr.value = param.newValue;
    jsColr.cssPlacehold = cssPlacehold;
//    jsColr.inlineParam = param.inlineParam;
//    jsColr.currCssMode = cssMode ? cssMode : param.cssMode;
    jsColr.fromString(jsColr.value) || jsColr.exportColor();
}

// -----------------------------------------------------------------------------
function initParamValues(cssPlacehold, objParam) {
    objParam.oldValue = cssColorValues[cssPlacehold.replace(/-.*/, '')];
    objParam.newValue = objParam.oldValue;
}

// -----------------------------------------------------------------------------
function setParamInlineAndRole(cssPlacehold, objParam) {
    let param = cssPlacehold.replace(/.*_/g, '');
    let baseType = param.replace(/-.*/, '');
    let divSide = param.replace(/.*-/, '-');

//    objParam.cssPlacehold = param.replace(/(color)|(hover)|(activ).*/,'');

    switch (baseType) {
        case "backactiv":
            objParam.cssMode = 'activ';
            objParam.inlineParam = 'background-color';
            objParam.editingTool = RADIO_TOOL;
            break;
        case "backcolor":
            objParam.cssMode = 'idle';
            objParam.inlineParam = 'background-color';
            objParam.editingTool = RADIO_TOOL;
            break;
        case "backhover":
            objParam.cssMode = 'hover';
            objParam.inlineParam = 'background-color';
            objParam.editingTool = RADIO_TOOL;
            break;

        case "textactiv":
            objParam.cssMode = 'activ';
            objParam.inlineParam = 'color';
            objParam.editingTool = RADIO_TOOL;
            break;
        case "textcolor":
            objParam.cssMode = 'idle';
            objParam.inlineParam = 'color';
            objParam.editingTool = RADIO_TOOL;
            break;
        case "texthover":
            objParam.cssMode = 'hover';
            objParam.inlineParam = 'color';
            objParam.editingTool = RADIO_TOOL;
            break;

        case "bordpixel":
            objParam.inlineParam = 'border' + '-' + divSide;
            objParam.inlineParamIdx = BORD_SHAPE;
            objParam.editingTool = TEXT_TOOL;
            break;
        case "bordcolor":
            objParam.inlineParam = 'border' + '-' + divSide;
            objParam.inlineParamIdx = BORD_COLOR;
            objParam.editingTool = RADIO_TOOL;
            break;
    }
}

// -----------------------------------------------------------------------------
function setCssMode(jsColr, newCssMode) {
    jsColr.currCssMode = newCssMode;

    let styleElem = jsColr.styleElement;
    let cssToSet = getCurrcssParams(jsColr);

    styleElem.removeAttribute('style');

    let cssElem;
//    let inlineStyleTxt;
    for (let i in cssToSet) {
        cssElem = cssToSet[i];
        styleElem.style[cssElem.inlineParam] = cssElem.newValue;
//        inlineStyleTxt += ',' + cssElem.cssPlacehold;
    }
//    styleElem.style = inlineStyleTxt.substr(1);
}

// -----------------------------------------------------------------------------
// Gather all elements for current mode (idle | hover | activ) in an array
function getCurrcssParams(jsColr) {
    let jsColrParams = jsColr.cssParams;

    let currcssParams = Array();
    let par;
    let isAny, isCurrent;
    let inlineParam, borderPar, borderTop, borderLeft, borderRight, borderBottom;

    for (const cssPlacehold of Object.keys(jsColrParams)) {
        par = jsColrParams[cssPlacehold];
        isAny = (par['cssMode'] === '');
        isCurrent = (par['cssMode'] === jsColr.currCssMode);
        inlineParam = par['inlineParam'];

//        if ((isAny || isCurrent) && par.editingTool === RADIO_TOOL) {
//            currcssParams.push(par);

        if ((isAny || isCurrent) && par.editingTool === RADIO_TOOL) {
            switch (inlineParam) {
                case 'border':
                    if (!borderPar) borderPar = makeBorderParam(inlineParam);
                    borderPar.newValue = borderPar.newValue.replace(par['inlineParamIdx'], par['newValue']);
                    break;
                case 'border-top':
                    if (!borderTop) borderTop = makeBorderParam(inlineParam);
                    borderTop.newValue = borderTop.newValue.replace(par['inlineParamIdx'], par['newValue']);
                    break;
                case 'border-left':
                    if (!borderLeft) borderLeft = makeBorderParam(inlineParam);
                    borderLeft.newValue = borderLeft.newValue.replace(par['inlineParamIdx'], par['newValue']);
                    break;
                case 'border-bottom':
                    if (!borderBottom) borderBottom = makeBorderParam(inlineParam);
                    borderBottom.newValue = borderBottom.newValue.replace(par['inlineParamIdx'], par['newValue']);
                    break;
                case 'border-right':
                    if (!borderRight) borderRight = makeBorderParam(inlineParam);
                    borderRight.newValue = borderRight.newValue.replace(par['inlineParamIdx'], par['newValue']);
                    break;
                default:
                    currcssParams.push(par);
            }
            currcssParams.push(par);
        }
        currcssParams.push(par);
    }

    if (borderPar) currcssParams.push(borderPar);
    if (borderTop) currcssParams.push(borderTop);
    if (borderLeft) currcssParams.push(borderLeft);
    if (borderBottom) currcssParams.push(borderBottom);
    if (borderRight) currcssParams.push(borderRight);

    return currcssParams;
}

// -----------------------------------------------------------------------------
function getComputedCss(element, cssProp) {
    return window.getComputedStyle(element).getPropertyValue(cssProp);
}

// -----------------------------------------------------------------------------
function checkError(paramsList) {
    if (!paramsList == null) {
        throw "JSColor for " + jsColr.styleElement.id + " - paramsList == null (none passed to the constructor).";
        return false;
    }
    else if (paramsList.length == 0) {
        throw "JSColor for " + jsColr.styleElement.id + " - paramsList.length == 0 (empty array passed to the constructor).";
        return false;
    }
    return true;
}

// -----------------------------------------------------------------------------
function digJscControlName(target){
    let parent = target;
    while (parent) {
        if (parent._jscControlName)
            return parent._jscControlName;
        else
            parent = parent.parentNode;
    }    
    return false;
}