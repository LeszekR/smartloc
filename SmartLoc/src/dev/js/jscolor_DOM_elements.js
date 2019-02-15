"use strict";
// =============================================================================
// jscolor takes all class parameters as string from DOM element's class list.
// Then it creates new jscolor object to which it adds fields retrieving them from the string.
// Finally it replaces the whole 'jscolor' class name and its parameters in the 
// DOM element's class list with  just 'jscoloractive' class leaving the 
// DOM element clean for browser to render.
//
// inlineCss: all placeholders used in '0010_kolory.css' here have to be stripped 
// of their final part of type: 'color', 'hover', activ'.
// (e.g. 'przyc__back_idle', 'przyc__back_hovr', 'przyc__back_actv' here has to be 
// cut down to 'przyc_back').
// This way, independently of its current modeGroup, the jscolor object will replace
// the inline css template placeholders with values for this mode.
//
function makeJscWindowElemsArr() {
    let jscWindowElems = [];
    jscWindowElems.push({
        domNode: dajElemPoId("prawa_menu"),
        params: [
            'okno__back_alla',
            'bord_okno__colr_alla',
            'bord_cienki__pixel_alla',
            'bord_gruby__pixel_alla']});

    jscWindowElems.push({
        domNode: dajElemPoId("prz_jscolor"),
        params: [
            'przyc__back_idle',
            'przyc__text_idle',
            'przyc__back_hovr',
            'przyc__text_hovr',
            'przyc__back_actv',
            'przyc__text_actv',
            'bord_cienki__pixel_alla',
            'bord_okno__colr_alla']});

    jscWindowElems.push({
        domNode: dajElemPoId("szyba"),
        params: ['szyba__back_alla']});

    jscWindowElems.push({
        domNode: dajElemPoId('wiadomosc_zdjecie_duze'),
        params: ['zdj_duze__back']});

    // truk rows
    for (let i in [0, 1, 2]) {
        let wrsz = document.getElementById('wiersz_' + i);
        if (wrsz) {
            jscWindowElems.push({
                domNode: getFieldOfRow(wrsz, 'nr_zlec_naszego'),
                params: ['sam__back_idle', 'sam__back_hovr', 'sam__back_mrkd', 'sam__back_chkb',
                    'bord_tab__colr_alla', 'bord_tab__pixel_alla']});
            jscWindowElems.push({
                domNode: getFieldOfRow(wrsz, 'div_ost_odpyt'),
                params: ['jest_ok__back_good', 'ostrzez__back_wrng', 'alarm__back_alrm']});
            jscWindowElems.push({
                domNode: getFieldOfRow(wrsz, 'div_czas_dojazdu'),
                params: ['jest_ok__back_good', 'ostrzez__back_wrng', 'alarm__back_alrm']});
            jscWindowElems.push({
                domNode: getFieldOfRow(wrsz, 'div_nowa_wiadom'),
                params: ['jest_ok__back_good', 'ostrzez__back_wrng', 'alarm__back_alrm']});
            jscWindowElems.push({
                domNode: getFieldOfRow(wrsz, 'div_tel_aktywny'),
                params: ['jest_ok__back_good', 'ostrzez__back_wrng', 'alarm__back_alrm']});
        }
    }

    return jscWindowElems;
}
//------------------------------------------------------------------------------
function makeJscMsgElemsArr(msgInOut) {
    let msgData, msgNode, jscMsgElems = [];
    for (msgData of msgInOut) {
        msgNode = msgData['wiadomosc'].getElementsByClassName('wiadom_tresc')[0];
        if (isMsgIncoming(msgData))
            jscMsgElems.push({
                domNode: msgNode,
                params: [
                    'wiad_prz__back_hovr',
                    'wiad_prz__back_idle',
                    'wiad_prz__back_mrkd']});
        else
            jscMsgElems.push({
                domNode: msgNode,
                params: [
                    'wiad_wych__back_hovr',
                    'wiad_wych__back_idle',
                    'wiad_wych__back_mrkd']});
    }
    return jscMsgElems;
}


//==============================================================================
function addJscToMsgs(routeData) {
    let msgInOut = getMsgsInOut(routeData);
    if (!msgInOut)
        return;

    let jscMsgElems = makeJscMsgElemsArr(msgInOut);
    addJscolorClasses(jscMsgElems);
    let jsc = window.jscolor();
    jsc.installByClassName(jsc.lookupClass);
}
//------------------------------------------------------------------------------
function getMsgsInOut(routeData) {
    let msgData = routeData['wiadomosci'];
    if (msgData.length === 0)
        return false;

    let msg, incoming, msgIn = false, msgOut = false, msgInOut = [], i = 0;
    for (msg of msgData) {
        incoming = isMsgIncoming(msg);
        if (!msgIn && incoming) {
            msgIn = true;
            msgInOut[i] = msg;
            i++;
        }
        else if (!msgOut && !incoming) {
            msgOut = true;
            msgInOut[i] = msg;
            i++;
        }
        if (msgIn && msgOut)
            break;
    }
    return msgInOut;
}
//------------------------------------------------------------------------------
function isMsgIncoming(msgData) {
    return msgData.od_kier > 0;
}
//------------------------------------------------------------------------------
function getFieldOfRow(rowElem, className) {
    return rowElem.getElementsByClassName(className)[0];
}
   