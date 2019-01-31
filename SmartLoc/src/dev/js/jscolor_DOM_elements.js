"use strict"
 
 
// Adding class "jscolor" to all the chosen DOM elements
// =============================================================================
 addJscolorClasses();
 
 
// =============================================================================
function makeElementArr() {
    let elementsOfDOM = [];
    
    elementsOfDOM.push({id: "prawa_menu",
                        params: ['okno_backcolor',
                                'bord_okno_bordcolor',
                                'bord_cienki_bordpixel',
                                'bord_gruby_bordpixel']});

    elementsOfDOM.push({id: "prz_jscolor",
                        params: ['przyc_backcolor',
                                'przyc_textcolor',
                                'przyc_backhover',
                                'przyc_texthover',
                                'przyc_backactiv',
                                'przyc_textactiv',
                                'bord_cienki_bordpixel',
                                'bord_okno_bordcolor']});
    return elementsOfDOM;
}

// -----------------------------------------------------------------------------
function addJscolorClasses() {
    let elementArr = makeElementArr();
    let baseTxt = "jscolor {onFineChange:'setTextColor(this)', paramsList:[";
    let endTxt =  "]}"

    let elem, domNode, id, paramsTxt, classList;
    
    for (let i in elementArr) {
        elem = elementArr[i];
        id = elem.id;
        paramsTxt = paramsToString(elem.params);
        
        domNode = document.getElementById(id);
        classList = domNode.getAttribute("class");
        
        domNode.removeAttribute("class");
        domNode.setAttribute('class', classList + ' ' + baseTxt + paramsTxt + endTxt);
    }
}

// -----------------------------------------------------------------------------
function paramsToString(arr){
    let arrString = '';
    for (let i in arr) 
        arrString += ',' + "'" + arr[i] + "'";
    return arrString.substr(1);
}
   