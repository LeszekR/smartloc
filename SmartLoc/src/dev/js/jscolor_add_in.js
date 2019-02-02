"use strict"


const BORD_SHAPE = 'BORD-SHAPE';
const BORD_COLOR = 'BORD-COLOR';


// Add-in for jscolor
// =============================================================================
function setTextColor(jsCol) {
    let newColor = jsCol.toHEXString();
    jsCol.styleElement.style[jsCol.cssParam] = newColor;
//    toggleColorCss(jsCol.cssPlaceholder, newColor);
}

// -----------------------------------------------------------------------------
function jscolorOnCreate(jsColr) {

    let paramsList = jsColr.paramsList;

    // check if params hwave been passed properly
    if (!checkError(paramsList))
        return;

    // build cssParams object with all params to control in linked DOM element
    jsColr.cssParams = {};
    let i, paramName, objParam; //, initParamName;

    for (i in paramsList) {
        paramName = paramsList[i];
        objParam = makeParameter();
        initParamValues(paramName, objParam);
        setParamInlineAndRole(paramName, objParam);
        jsColr.cssParams[paramName] = objParam;
    }

    // set initial color, cssParam and mode
    setCurrentParams(jsColr, paramsList[0], 'idle');


    // TU PRERWAŁEM
    //4.	create radio    
}

// -----------------------------------------------------------------------------
function makeParameter(cssInlParam, newVal) {
//function makeParameter() {
    return {
        cssMode: '',
        editingTool: '',
        cssParam: cssInlParam,
        cssParamIdx: '',
//        cssPlacehold: '',
        newValue: newVal,
        oldValue: ''
    };
}

// -----------------------------------------------------------------------------
function makeBorderParam(cssInlParam) {
    return makeParameter(cssInlParam, BORD_SHAPE + ' ' + BORD_COLOR);
}

// -----------------------------------------------------------------------------
function setCurrentParams(jsColr, paramName, cssMode) {
    let param = jsColr.cssParams[paramName];
    jsColr.value = param.newValue;
    jsColr.cssPlaceholder = paramName;
    jsColr.cssParam = param.cssParam;
    jsColr.currentMode = cssMode ? cssMode : param.cssMode;
    jsColr.fromString(jsColr.value) || jsColr.exportColor();
}

// -----------------------------------------------------------------------------
function initParamValues(paramName, objParam) {
    objParam.oldValue = cssColorValues[paramName.replace(/-.*/, '')];
    objParam.newValue = objParam.oldValue;
}

// -----------------------------------------------------------------------------
function setParamInlineAndRole(paramName, objParam) {
    let param = paramName.replace(/.*_/g, '');
    let baseType = param.replace(/-.*/, '');
    let divSide = param.replace(/.*-/, '-');

//    objParam.cssPlacehold = param.replace(/(color)|(hover)|(activ).*/,'');

    switch (baseType) {
        case "backactiv":
            objParam.cssParam = 'background-color';
            objParam.cssMode = 'activ';
            objParam.editingTool = 'radio';
            break;
        case "backcolor":
            objParam.cssParam = 'background-color';
            objParam.cssMode = 'idle';
            objParam.editingTool = 'radio';
            break;
        case "backhover":
            objParam.cssParam = 'background-color';
            objParam.cssMode = 'hover';
            objParam.editingTool = 'radio';
            break;

        case "textactiv":
            objParam.cssParam = 'color';
            objParam.cssMode = 'activ';
            objParam.editingTool = 'radio';
            break;
        case "textcolor":
            objParam.cssParam = 'color';
            objParam.cssMode = 'idle';
            objParam.editingTool = 'radio';
            break;
        case "texthover":
            objParam.cssParam = 'color';
            objParam.cssMode = 'hover';
            objParam.editingTool = 'radio';
            break;

        case "bordpixel":
            objParam.cssParam = 'border' + divSide;
            objParam.cssParamIdx = BORD_SHAPE;
            objParam.editingTool = 'textfield';
            break;
        case "bordcolor":
            objParam.cssParam = 'border' + divSide;
            objParam.cssParamIdx = BORD_COLOR;
            objParam.editingTool = 'radio';
            break;
    }
}

// -----------------------------------------------------------------------------
function setCssMode(jsColr, newCssMode) {
    jsColr.currentMode = newCssMode;

    let styleElem = jsColr.styleElement;
    let cssToSet = getCurrCssParams(jsColr);

    styleElem.removeAttribute('style');

    let cssElem;
//    let inlineStyleTxt;
    for (let i in cssToSet) {
        cssElem = cssToSet[i];
        styleElem.style[cssElem.cssParam] = cssElem.newValue;
//        inlineStyleTxt += ',' + cssElem.cssPlacehold;
    }
//    styleElem.style = inlineStyleTxt.substr(1);
}

// -----------------------------------------------------------------------------
// Gather all elements for current mode (idle | hover | activ) in an array
function getCurrCssParams(jsColr) {
    let jsColrParams = jsColr.cssParams;

    let currCssParams = Array();
    let par;
    let isAny, isCurrent;
    let cssInlParam, borderPar, borderTop, borderLeft, borderRight, borderBottom;

    for (const paramName of Object.keys(jsColrParams)) {
        par = jsColrParams[paramName];
        isAny = (par['cssMode'] === '');
        isCurrent = (par['cssMode'] === jsColr.currentMode);
        cssInlParam = par['cssParam'];

//        if ((isAny || isCurrent) && par.editingTool === 'radio') {
//            currCssParams.push(par);

        if ((isAny || isCurrent) && par.editingTool === 'radio') {
            switch (cssInlParam) {
                case 'border':
                    if (!borderPar) borderPar = makeBorderParam(cssInlParam);
                    borderPar.newValue = borderPar.newValue.replace(par['cssParamIdx'], par['newValue']);
                    break;
                case 'border-top':
                    if (!borderTop) borderTop = makeBorderParam(cssInlParam);
                    borderTop.newValue = borderTop.newValue.replace(par['cssParamIdx'], par['newValue']);
                    break;
                case 'border-left':
                    if (!borderLeft) borderLeft = makeBorderParam(cssInlParam);
                    borderLeft.newValue = borderLeft.newValue.replace(par['cssParamIdx'], par['newValue']);
                    break;
                case 'border-bottom':
                    if (!borderBottom) borderBottom = makeBorderParam(cssInlParam);
                    borderBottom.newValue = borderBottom.newValue.replace(par['cssParamIdx'], par['newValue']);
                    break;
                case 'border-right':
                    if (!borderRight) borderRight = makeBorderParam(cssInlParam);
                    borderRight.newValue = borderRight.newValue.replace(par['cssParamIdx'], par['newValue']);
                    break;
                default:
                    currCssParams.push(par);
            }
            currCssParams.push(par);
        }
        currCssParams.push(par);
    }

    if (borderPar) currCssParams.push(borderPar);
    if (borderTop) currCssParams.push(borderTop);
    if (borderLeft) currCssParams.push(borderLeft);
    if (borderBottom) currCssParams.push(borderBottom);
    if (borderRight) currCssParams.push(borderRight);

    return currCssParams;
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
            return true;
        else
            parent = parent.parentNode;
    }    
    return false;
}