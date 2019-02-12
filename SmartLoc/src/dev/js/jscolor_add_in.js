"use strict"


const BORD_SHAPE = 'BORD-SHAPE';
const BORD_COLOR = 'BORD-COLOR';


// Add-in for jscolor
// =============================================================================
function setJscMode(jsColr, cssPlacehold) {
    jsColr.cssPlacehold = cssPlacehold;
    jsColr.value = jsColr.cssParams[cssPlacehold].newValue;

    let mouseMode = getMouseMode(jsColr);
    let showNew = getShowNew(jsColr, mouseMode);

    toggleResetBut(jsColr, showNew);
    fireJscRedrawPad(jsColr, cssPlacehold)
    showStyleForMouseMode(jsColr, mouseMode, showNew);
}
// -----------------------------------------------------------------------------
function fireJscRedrawPad(jsColr) {
    jsColr.fromString(jsColr.value) || jsColr.exportColor();
}
// -----------------------------------------------------------------------------
function initParamValues(cssPlacehold, cssParam) {
    cssParam.oldValue = getGlobPlacehValue(cssPlacehold);
    cssParam.newValue = cssParam.oldValue;
}
// -----------------------------------------------------------------------------
function setParamMousemodeInlineEditool(cssPlacehold, objParam) {
//    let param = cssPlacehold.replace(/.*_/g, '');
//    let baseType = param.replace(/-.*/, '');

    let paramBaseMode = cssPlacehold.replace(/.*__/, '').split('_');
    let base = paramBaseMode[0];
    let mode = paramBaseMode[1];

    switch (base) {
        case "back":
            objParam.mouseMode = mode;
            objParam.inlineParam = 'background-color';
            objParam.editingTool = RADIO_TOOL;
            break;
//        case "backidle":
//            objParam.mouseMode = 'idle';
//            objParam.inlineParam = 'background-color';
//            objParam.editingTool = RADIO_TOOL;
//            break;
//        case "backhover":
//            objParam.mouseMode = 'hover';
//            objParam.inlineParam = 'background-color';
//            objParam.editingTool = RADIO_TOOL;
//            break;
//        case "backactiv":
//            objParam.mouseMode = 'activ';
//            objParam.inlineParam = 'background-color';
//            objParam.editingTool = RADIO_TOOL;
//            break;
//        case "backalarm":
//            objParam.mouseMode = 'alarm';
//            objParam.inlineParam = 'background-color';
//            objParam.editingTool = RADIO_TOOL;
//            break;
//        case "backwarng":
//            objParam.mouseMode = 'warng';
//            objParam.inlineParam = 'background-color';
//            objParam.editingTool = RADIO_TOOL;
//            break;

        case "text":
            objParam.mouseMode = mode;
            objParam.inlineParam = 'color';
            objParam.editingTool = RADIO_TOOL;
            break;
//        case "textidle":
//            objParam.mouseMode = 'idle';
//            objParam.inlineParam = 'color';
//            objParam.editingTool = RADIO_TOOL;
//            break;
//        case "texthover":
//            objParam.mouseMode = 'hover';
//            objParam.inlineParam = 'color';
//            objParam.editingTool = RADIO_TOOL;
//            break;
//        case "textactiv":
//            objParam.mouseMode = 'activ';
//            objParam.inlineParam = 'color';
//            objParam.editingTool = RADIO_TOOL;
//            break;

        case "bord":
            objParam.editingTool = RADIO_TOOL;
            break;

        case "pixel":
            objParam.inlineParamConst = 'px solid';
            objParam.editingTool = TEXT_TOOL;
            break;
    }
}
// -----------------------------------------------------------------------------
function setJscMouseMode(jsColr, mouseMode) {
    jsColr.currCssMode = mouseMode;

    let styleElem = jsColr.styleElement;
    let cssParams = getCurrCssParams(jsColr);

    styleElem.removeAttribute('style');

    let cssParam;
    for (let i in cssParams) {
        cssParam = cssParams[i];
        styleElem.style[cssParam.inlineParam] = cssParam.newValue;
    }
}
// -----------------------------------------------------------------------------
// Gather all elements for current mode (idle | hover | activ) in an array
function getCurrCssParams(jsColr) {
    let jsColrParams = jsColr.cssParams;

    let currCssParams = Array();
    let par;
    let isAny, isCurrent;
    let inlineParam, borderPar, borderTop, borderLeft, borderRight, borderBottom;

    for (const cssPlacehold of Object.keys(jsColrParams)) {
        par = jsColrParams[cssPlacehold];
        isAny = (par['mouseMode'] === '');
        isCurrent = (par['mouseMode'] === jsColr.currCssMode);
        inlineParam = par['inlineParam'];

        if ((isAny || isCurrent) && par.editingTool === RADIO_TOOL) {
            switch (inlineParam) {
                case 'border':
                    if (!borderPar)
                        borderPar = makeBorderParam(inlineParam);
                    borderPar.newValue = borderPar.newValue.replace(par['inlineParamPlacehold'], par['newValue']);
                    break;
                case 'border-top':
                    if (!borderTop)
                        borderTop = makeBorderParam(inlineParam);
                    borderTop.newValue = borderTop.newValue.replace(par['inlineParamPlacehold'], par['newValue']);
                    break;
                case 'border-left':
                    if (!borderLeft)
                        borderLeft = makeBorderParam(inlineParam);
                    borderLeft.newValue = borderLeft.newValue.replace(par['inlineParamPlacehold'], par['newValue']);
                    break;
                case 'border-bottom':
                    if (!borderBottom)
                        borderBottom = makeBorderParam(inlineParam);
                    borderBottom.newValue = borderBottom.newValue.replace(par['inlineParamPlacehold'], par['newValue']);
                    break;
                case 'border-right':
                    if (!borderRight)
                        borderRight = makeBorderParam(inlineParam);
                    borderRight.newValue = borderRight.newValue.replace(par['inlineParamPlacehold'], par['newValue']);
                    break;
                default:
                    currCssParams.push(par);
            }
            currCssParams.push(par);
        }
        currCssParams.push(par);
    }

    if (borderPar)
        currCssParams.push(borderPar);
    if (borderTop)
        currCssParams.push(borderTop);
    if (borderLeft)
        currCssParams.push(borderLeft);
    if (borderBottom)
        currCssParams.push(borderBottom);
    if (borderRight)
        currCssParams.push(borderRight);

    return currCssParams;
}
// -----------------------------------------------------------------------------
function addJscolorClasses(elementArr) {
    let baseTxt = "jscolor {onFineChange:'onColorPickerChange(this)',";
    let paramsTxt;
    let paramsArrString;
    let endTxt = "}"
    let classFullTxt;

//    let elem, domNode, id, classList;
    let elem, domNode, classList;

    for (let i in elementArr) {
        elem = elementArr[i];
//        id = elem.id;
        paramsArrString = paramsToString(elem.params);
        paramsTxt = "paramsList:[~]".replace('~', paramsArrString);

//        domNode = document.getElementById(id);
        domNode = elem.domNode;
        classList = domNode.getAttribute("class");
        classList = (classList === null) ? '' : classList + ' ';

        classFullTxt = classList + baseTxt + paramsTxt + endTxt;

        domNode.removeAttribute("class");
        domNode.setAttribute('class', classFullTxt);
    }
}
//------------------------------------------------------------------------------
function resetJscolorsAll() {
    let jsColorOwners = document.getElementsByClassName('jscolor');
    let elem, cssParams, jsColr;
    for (elem of jsColorOwners) {
        jsColr = elem._jscLinkedInstance;
        cssParams = jsColr.cssParams;
        if (cssParams) {
            resetCssParams(cssParams);
            resetShowNew(jsColr);
            toggleResetBut(jsColr, false);
            elem.style = '';
        }
    }
}
// -----------------------------------------------------------------------------
function resetCssParams(cssParams) {
    let cssPlacehold;
    for (cssPlacehold of Object.keys(cssParams))
        if (cssParams.hasOwnProperty(cssPlacehold))
            initParamValues(cssPlacehold, cssParams[cssPlacehold]);
}
// -----------------------------------------------------------------------------
function resetShowNew(jsColr) {
    let mouseMode;
    let showNewObj = jsColr.showNew;
    for (mouseMode of Object.keys(showNewObj))
        if (showNewObj.hasOwnProperty(mouseMode))
            setShowNew(jsColr, mouseMode, false);
}
// -----------------------------------------------------------------------------
function makeParameter(inlineParam, newVal) {
    return {
        mouseMode: '',
        inlineParam: inlineParam,
        editingTool: '',
        newValue: newVal,
        oldValue: newVal
    };
}
// -----------------------------------------------------------------------------
function paramsToString(arr) {
    let arrString = '';
    for (let i in arr)
        arrString += ',' + "'" + arr[i] + "'";
    return arrString.substr(1);
}
// -----------------------------------------------------------------------------
function makeBorderParam(inlineParam) {
    return makeParameter(inlineParam, BORD_SHAPE + ' ' + BORD_COLOR);
}
// -----------------------------------------------------------------------------
function getComputedCss(element, cssProp) {
    return window.getComputedStyle(element).getPropertyValue(cssProp);
}
// -----------------------------------------------------------------------------
function checkError(paramsList) {
    if (!paramsList)
        throw "JSColor for " + jsColr.styleElement.id + " - paramsList == null (none passed to the constructor).";
    else if (paramsList.length == 0)
        throw "JSColor for " + jsColr.styleElement.id + " - paramsList.length == 0 (empty array passed to the constructor).";
}
