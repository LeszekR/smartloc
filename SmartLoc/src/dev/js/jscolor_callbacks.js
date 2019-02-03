const idle_MODE = "idle";
const hover_MODE = "hover";
const activ_MODE = "activ";


// =============================================================================
function onColorRadioClick(e) {
    let target = e.target || e.srcElement;
//    alert(target.mouseMode + '\n' + target.cssPlacehold);
    setCurrentParams(target.jscParent, target.cssPlacehold, target.mouseMode);
}

// -----------------------------------------------------------------------------
function onBorderTxtChange(e) {
    let target = e.target || e.srcElement;
    alert(target.mouseMode + '\n' + target.cssPlacehold + '\n' + target.value + 'px');
}

// -----------------------------------------------------------------------------
function onJscOkClick(e) {
    let target = e.target || e.srcElement;
    let jscParent = target.jscParent;
    toggleColorCss(jscParent.cssPlacehold, jscParent.cssParams[jscParent.cssPlacehold].newColor);
}

// -----------------------------------------------------------------------------
function onJscResetClick(e) {
    let target = e.target || e.srcElement;
    target.jscParent.styleElement.style = null;
}

// -----------------------------------------------------------------------------
function onJscSubmitClick() {
    alert('onJscSubmitClick() not implemented yet');   
}



// =============================================================================
