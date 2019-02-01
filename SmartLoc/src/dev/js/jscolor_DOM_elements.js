"use strict";
 
 
// Adding class "jscolor" to all the chosen DOM elements
// =============================================================================
 addJscolorClasses();
 
 
// =============================================================================
// jscolor takes all class parameters as string from DOM element's class list.
// Then it creates new jscolor object to which it adds fields retrieving them from the string.
// Finally it replaces the whole 'jscolor' class name and its parameters in the 
// DOM element's class list with  just 'jscolor-active' class leaving the 
// DOM element clean for browser to render.
//
// inlineCss: all placeholders used in '0010_kolory.css' here have to be stripped 
// of their final part of type: 'color', 'hover', activ'.
// (e.g. 'przyc_backcolor', 'przyc_backhover', 'przyc_backactiv' here has to be 
// cut down to 'przyc_back').
// This way, independently of its current cssMode, the jscolor object will replace
// the inline css template placeholders with values for this mode.
//
function makeElementArr() {
    let elementsOfDOM = [];
    
    elementsOfDOM.push({id: "prawa_menu",
                        params: ['okno_backcolor',
                                'bord_okno_bordcolor',
                                'bord_cienki_bordpixel',
                                'bord_gruby_bordpixel']});
//                            ,
//                        inlineCss: 
//                                'border-top: bord_cienki_bordpixel bord_okno_bord,' +
//                                'border-left: none,' +
//                                'border-bottom: bord_gruby_bordpixel bord_okno_bord,' +
//                                'border-right: none,' +
//                                'background-: okno_back'});

    elementsOfDOM.push({id: "prz_jscolor",
                        params: ['przyc_backcolor',
                                'przyc_textcolor',
                                'przyc_backhover',
                                'przyc_texthover',
                                'przyc_backactiv',
                                'przyc_textactiv',
                                'bord_cienki_bordpixel',
                                'bord_okno_bordcolor']});
//                            ,
//                        inlineCss: 
//                                'przyc_back,bord_cienki_bordpixel,' +
//                                'bord_okno_bord,przyc_text'});
    return elementsOfDOM;
}

// -----------------------------------------------------------------------------
function addJscolorClasses() {
    let baseTxt = "jscolor {onFineChange:'setTextColor(this)',";
    let paramsTxt;
    let paramsArrString;
//    let inlineTxt;
    let endTxt =  "}"
    let classFullTxt;

    let elementArr = makeElementArr();
    let elem, domNode, id, classList;
    
    for (let i in elementArr) {
        elem = elementArr[i];
        id = elem.id;
        paramsArrString = paramsToString(elem.params);
        paramsTxt = "paramsList:[~]".replace('~', paramsArrString);
//        paramsTxt = ',' + paramsTxt.replace('~', paramsToString(elem.params));
//        inlineTxt = ',' + elem.inlineCss;
        
        domNode = document.getElementById(id);
        classList = domNode.getAttribute("class");
        classList = (classList === null) ? '' : classList + ' ';
        
        classFullTxt = classList + baseTxt + paramsTxt + endTxt;
//        classFullTxt = classList + ' ' + baseTxt + paramsTxt + inlineTxt + endTxt;

        domNode.removeAttribute("class");
        domNode.setAttribute('class', classFullTxt);
    }
}

// -----------------------------------------------------------------------------
function paramsToString(arr){
    let arrString = '';
    for (let i in arr) 
        arrString += ',' + "'" + arr[i] + "'";
    return arrString.substr(1);
}
   