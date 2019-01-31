"use strict"


//const BORD_SHAPE = 'BORD-SHAPE';
//const BORD_COLOR = 'BORD-COLOR';


// Add-in for jscolor
// =============================================================================
function setTextColor(jsCol) {
    let newColor = jsCol.toHEXString();
//    jsCol.styleElement.style[jsCol.inlineCss] = newColor;
    toggleColorCss(jsCol.cssPlaceholder, newColor);
}

// -----------------------------------------------------------------------------
function jscolorOnCreate(jsColr) {

    let paramsList = jsColr.paramsList;

    // check if params hwave been passed properly
    if (!checkError(paramsList)) return;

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

    // set initial color, inlineCss and mode
    setCurrentParams(jsColr, paramsList[0], 'idle');
    

    // TU PRERWAŁEM
    //4.	create radio    
}

// -----------------------------------------------------------------------------
//function makeParameter(inlCss, newVal) {
function makeParameter() {
    return {
        cssMode: '',
        editingTool: '',
//        inlineCss: inlCss,
//        inlineCssIdx: '',
        newValue: '',
        oldValue: ''
    };
}

// -----------------------------------------------------------------------------
function makeBorderParam(inlCss){
    return makeParameter(inlCss, BORD_SHAPE + ' ' + BORD_COLOR);
}

// -----------------------------------------------------------------------------
function setCurrentParams(jsColr, paramName, cssMode) {
    let param = jsColr.cssParams[paramName];
    jsColr.value = param.newValue;
    jsColr.cssPlaceholder = paramName;
//    jsColr.inlineCss = param.inlineCss;
    jsColr.currentMode = cssMode ? cssMode : param.cssMode;
    jsColr.fromString(jsColr.value) || jsColr.exportColor();
}

// -----------------------------------------------------------------------------
function initParamValues(paramName, objParam) {
    objParam.oldValue = cssColorValues[paramName.replace(/-.*/,'')];
    objParam.newValue = objParam.oldValue;
}

// -----------------------------------------------------------------------------
function setParamInlineAndRole(paramName, objParam) {
    let param = paramName.replace(/.*_/g, '');
    let baseType = param.replace(/-.*/, '');
    let divSide = param.replace(/.*-/, '-');

    switch (baseType) {
        case "backactiv":
//            objParam.inlineCss = 'background-color';
            objParam.cssMode = 'activ';
            objParam.editingTool = 'radio';
            break;
        case "backcolor":
//            objParam.inlineCss = 'background-color';
            objParam.cssMode = 'idle';
            objParam.editingTool = 'radio';
            break;
        case "backhover":
//            objParam.inlineCss = 'background-color';
            objParam.cssMode = 'hover';
            objParam.editingTool = 'radio';
            break;

        case "textactiv":
//            objParam.inlineCss = 'color';
            objParam.cssMode = 'activ';
            objParam.editingTool = 'radio';
            break;
        case "textcolor":
//            objParam.inlineCss = 'color';
            objParam.cssMode = 'idle';
            objParam.editingTool = 'radio';
            break;
        case "texthover":
//            objParam.inlineCss = 'color';
            objParam.cssMode = 'hover';
            objParam.editingTool = 'radio';
            break;

        case "bordpixel":
//            objParam.inlineCss = 'border' + divSide;
//            objParam.inlineCssIdx = BORD_SHAPE;
            objParam.editingTool = 'textfield';
            break;
        case "bordcolor":
//            objParam.inlineCss = 'border' + divSide;
//            objParam.inlineCssIdx = BORD_COLOR;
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
    for (let i in cssToSet) {
        cssElem = cssToSet[i];
        styleElem.style[cssElem.inlineCss] = cssElem.newValue;
    }
}

// -----------------------------------------------------------------------------
function getCurrCssParams(jsColr) {
    let jsColrParams = jsColr.cssParams;

    let currCssParams = Array();
    let par;
    let isAny, isCurrent;
//    let inlCss, borderPar, borderTop, borderLeft, borderRight, borderBottom;

    for (const paramName of Object.keys(jsColrParams)) {
        par = jsColrParams[paramName];
        isAny = (par['cssMode'] === '');
        isCurrent = (par['cssMode'] === jsColr.currentMode);
//        inlCss = par['inlineCss'];

        if ((isAny || isCurrent) && par.editingTool === 'radio') {
//            switch (inlCss) {
//                case 'border':
//                    if (!borderPar) borderPar = makeBorderParam(inlCss);
//                    borderPar.newValue = borderPar.newValue.replace(par['inlineCssIdx'], par['newValue']);
//                    break;
//                case 'border-top':
//                    if (!borderTop) borderTop = makeBorderParam(inlCss);
//                    borderTop.newValue = borderTop.newValue.replace(par['inlineCssIdx'], par['newValue']);
//                    break;
//                case 'border-left':
//                    if (!borderLeft) borderLeft = makeBorderParam(inlCss);
//                    borderLeft.newValue = borderLeft.newValue.replace(par['inlineCssIdx'], par['newValue']);
//                    break;
//                case 'border-bottom':
//                    if (!borderBottom) borderBottom = makeBorderParam(inlCss);
//                    borderBottom.newValue = borderBottom.newValue.replace(par['inlineCssIdx'], par['newValue']);
//                    break;
//                case 'border-right':
//                    if (!borderRight) borderRight = makeBorderParam(inlCss);
//                    borderRight.newValue = borderRight.newValue.replace(par['inlineCssIdx'], par['newValue']);
//                    break;
//                default:
//                    currCssParams.push(par);
//            }
            currCssParams.push(par);
        }
    }

//    if (borderPar) currCssParams.push(borderPar);
//    if (borderTop) currCssParams.push(borderTop);
//    if (borderLeft) currCssParams.push(borderLeft);
//    if (borderBottom) currCssParams.push(borderBottom);
//    if (borderRight) currCssParams.push(borderRight);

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