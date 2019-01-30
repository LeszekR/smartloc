"use strict"


// Add-in for jscolor
// =============================================================================
function jscolorOnCreate(jsColr) {

//    // ********************************
//    console.log("jscolorOnCreate() starts")
//    // ********************************

    jsColr.cssParams = {};
    let paramsList = jsColr.paramsList;

    // check error
    if (!paramsList == null) {
        throw "JSColor for " + jsColr.styleElement.id + " - paramsList == null (none have bben passed to the constructor).";
        return;
    }
    else if (paramsList.length == 0) {
        throw "JSColor for " + jsColr.styleElement.id + " - paramsList.length == 0 (empty array passed to the constructor).";
        return;
    }


    // build cssParams
    let i;
    for (i in paramsList) {
        var objParam = {
            oldValue : '',
            newValue : '',
            inlineCss : '',
            cssMode : ''
        }
        initParamValues(paramsList[i], objParam);
        setParamInlineAndRole(paramsList[i], objParam);

        jsColr.cssParams[paramsList[i]] = objParam;
    }

    // set initial color, inlineCss and mode
    let paramName = paramsList[0];
    setCurrentParams(jsColr, paramName);

    // TU PRERWAŁEM
    //4.	create radio    
     
//    // ********************************
//    console.log("jscolorOnCreate() ends")
//    // ********************************
}

// -----------------------------------------------------------------------------
function setCurrentParams(jsColr, paramName) {
    let param = jsColr.cssParams[paramName];
    jsColr.value = param.newValue;
    jsColr.inlineCss = param.inlineCss;
    jsColr.currentMode = param.cssMode;
}

// -----------------------------------------------------------------------------
function initParamValues(paramName, objParam) {
    objParam.oldValue = cssColorValues[paramName];
    objParam.newValue = objParam.oldValue;
}

// -----------------------------------------------------------------------------
function setParamInlineAndRole(paramName, objParam) {

    switch (paramName.replace(/.*_/g,'')) {
        case "backactiv":
            objParam.inlineCss = 'background-color';
            objParam.cssMode = 'activ';
            break;
        case "backcolor":
            objParam.inlineCss = 'background-color';
            objParam.cssMode = 'idle';
            break;
        case "backhover":
            objParam.inlineCss = 'background-color';
            objParam.cssMode = 'hover';
            break;

        case "textactiv":
            objParam.inlineCss = 'color';
            objParam.cssMode = 'activ';
            break;
        case "textcolor":
            objParam.inlineCss = 'color';
            objParam.cssMode = 'idle';
            break;
        case "texthover":
            objParam.inlineCss = 'color';
            objParam.cssMode = 'hover';
            break;

        case "bordcolor":
            objParam.inlineCss = 'border';
            break;
        case "bordpixel":
            objParam.inlineCss = 'border';
            break;
    }
}