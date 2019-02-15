"use strict";

// Globals controlling colors in css
// MOCK DATA
// =============================================================================
var cssPlaceholdGlobObj = {
    okno__back_alla: 'rgb(166,192,173)',
    okno_border__colr_idle: 'rgba(102,102,102,0.5)',

    butt_back__back_activ: 'rgb(51,153,102)',
    butt_back__back_idle: 'rgb(255,226,101)',
    butt_back__back_hover: 'rgb(246,199,0)',
    butt_bord__colr_idle: 'rgba(102,102,102,0.5)',
    butt_front__text_activ: 'rgb(255,226,101)',
    butt_front__text_idle: 'rgb(0,0,0)',
    butt_front__text_hover: 'rgb(0,0,0)',
    
    cienki_border__pixel_bord: '1px solid',
    gruby_border__pixel_bord: '2px solid',
    
    row_back__back_idle: 'rgb(230,230,230)',
    row_back__back_hover: 'rgb(239,255,239)',
    
    alarm_back_backalarm: 'rgb(255,143,143)',
    warn_back_backwarng: 'rgb(255,255,201)'
}

// -----------------------------------------------------------------------------
var cssLinkTemplate = "\
.main_screen {\n\
    position: absolute;\n\
    width: 100%;\n\
    height: 100%;\n\
    overflow-x: hidden;\n\
    overflow-y: scroll;\n\
}\n\
.bar {\n\
    /*position: absolute;*/\n\
    left: 0;   \n\
    width: 100%;\n\
    min-height: 9%;\n\
    padding: 8px;\n\
    background-color: okno__back_alla;\n\
    border-left: 0;\n\
    border-right: 0;\n\
    border-top: gruby_border__pixel_bord okno_border__colr_idle;\n\
    border-bottom: gruby_border__pixel_bord okno_border__colr_idle;\n\
}\n\
.middle {\n\
    /*position: static;*/\n\
    width: 100%;\n\
    height: 78%;\n\
}\n\
.tab_mid {\n\
    width: 100%;\n\
    height: 100%;\n\
}\n\
.top_bar {\n\
    height: 20px;\n\
    text-align: left;\n\
    width: 100%;\n\
    border-bottom: gruby_border__pixel_bord butt_bord__colr_idle;\n\
} \n\
.row {\n\
    display: block;\n\
    width: 100%;\n\
    height: 25px;\n\
    background-color: row_back__back_idle;\n\
    border-bottom: cienki_border__pixel_bord butt_bord__colr_idle;\n\
}\n\
.row:hover {\n\
    background-color: row_back__back_hover;\n\
}\n\
.butt {\n\
/*    position: static;\n\
    display: inline;*/\n\
    width: 150px;\n\
    height: 30px;\n\
    background-color: butt_back__back_idle;\n\
    color: butt_front__text_idle;\n\
    border: cienki_border__pixel_bord butt_bord__colr_idle;\n\
    border-bottom: gruby_border__pixel_bord butt_bord__colr_idle;\n\
    border-right: gruby_border__pixel_bord butt_bord__colr_idle;\n\
    font-weight: bold;\n\
}\n\
.butt:hover {\n\
    background-color: butt_back__back_hover;\n\
    color: butt_front__text_hover;\n\
}\n\
.butt:active {\n\
    background-color: butt_back__back_activ;\n\
    color: butt_front__text_activ;   \n\
    border-top: gruby_border__pixel_bord butt_bord__colr_idle;\n\
    border-left: gruby_border__pixel_bord butt_bord__colr_idle;\n\}\n\
.alarm {\n\
    background-color: alarm_back_backalarm;\n\
}\n\
.warning {\n\
    background-color: warn_back_backwarng;\n\
}\n\
#top_bar { top: 0;}\n\
#bottom_bar { bottom: 0;}\n\
";

// INITIATION OF MOCK VALUES
// =============================================================================
function makeJscWindowElemsArr_TEST() {
    let elementsOfDOM = [];
    
    elementsOfDOM.push({id: "top_bar",
                        params: ['okno__back_alla',
                                'okno_border__colr_idle',
                                'gruby_border__pixel_bord']});
    elementsOfDOM.push({id: "tab_row",
                        params: ['row_back__back_idle',
                                'row_back__back_hover',
                                'alarm_back_backalarm',
                                'warn_back_backwarng']});
    elementsOfDOM.push({id: "button2",
                        params: ['butt_back__back_idle',
                                'butt_front__text_idle',
                                'butt_back__back_hover',
                                'butt_front__text_hover',
                                'butt_back__back_activ',
                                'butt_front__text_activ',
                                'butt_bord__colr_idle',
                                'cienki_border__pixel_bord',
                                'gruby_border__pixel_bord']});
    return elementsOfDOM;
}

// -----------------------------------------------------------------------------
addJscolorClasses(makeJscWindowElemsArr_TEST());

// -----------------------------------------------------------------------------
changeGlobalCss();

