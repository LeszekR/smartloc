"use strict";

// Globals controlling colors in css
// MOCK DATA
// =============================================================================
var cssPlaceholdGlobObj = {
    okno_back_backidle: 'rgb(166,192,173)',
    okno_border_bordidle: 'rgba(102,102,102,0.5)',

    butt_back_backactiv: 'rgb(51,153,102)',
    butt_back_backidle: 'rgb(255,226,101)',
    butt_back_backhover: 'rgb(246,199,0)',
    butt_bord_bordidle: 'rgba(102,102,102,0.5)',
    butt_front_textactiv: 'rgb(255,226,101)',
    butt_front_textidle: 'rgb(0,0,0)',
    butt_front_texthover: 'rgb(0,0,0)',
    
    cienki_border_bordpixel: '1px solid',
    gruby_border_bordpixel: '2px solid',
    
    row_back_backidle: 'rgb(230,230,230)',
    row_back_backhover: 'rgb(239,255,239)',
    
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
    background-color: okno_back_backidle;\n\
    border-left: 0;\n\
    border-right: 0;\n\
    border-top: gruby_border_bordpixel okno_border_bordidle;\n\
    border-bottom: gruby_border_bordpixel okno_border_bordidle;\n\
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
    border-bottom: gruby_border_bordpixel butt_bord_bordidle;\n\
} \n\
.row {\n\
    display: block;\n\
    width: 100%;\n\
    height: 25px;\n\
    background-color: row_back_backidle;\n\
    border-bottom: cienki_border_bordpixel butt_bord_bordidle;\n\
}\n\
.row:hover {\n\
    background-color: row_back_backhover;\n\
}\n\
.butt {\n\
/*    position: static;\n\
    display: inline;*/\n\
    width: 150px;\n\
    height: 30px;\n\
    background-color: butt_back_backidle;\n\
    color: butt_front_textidle;\n\
    border: cienki_border_bordpixel butt_bord_bordidle;\n\
    border-bottom: gruby_border_bordpixel butt_bord_bordidle;\n\
    border-right: gruby_border_bordpixel butt_bord_bordidle;\n\
    font-weight: bold;\n\
}\n\
.butt:hover {\n\
    background-color: butt_back_backhover;\n\
    color: butt_front_texthover;\n\
}\n\
.butt:active {\n\
    background-color: butt_back_backactiv;\n\
    color: butt_front_textactiv;   \n\
    border-top: gruby_border_bordpixel butt_bord_bordidle;\n\
    border-left: gruby_border_bordpixel butt_bord_bordidle;\n\}\n\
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
                        params: ['okno_back_backidle',
                                'okno_border_bordidle',
                                'gruby_border_bordpixel']});
    elementsOfDOM.push({id: "tab_row",
                        params: ['row_back_backidle',
                                'row_back_backhover',
                                'alarm_back_backalarm',
                                'warn_back_backwarng']});
    elementsOfDOM.push({id: "button2",
                        params: ['butt_back_backidle',
                                'butt_front_textidle',
                                'butt_back_backhover',
                                'butt_front_texthover',
                                'butt_back_backactiv',
                                'butt_front_textactiv',
                                'butt_bord_bordidle',
                                'cienki_border_bordpixel',
                                'gruby_border_bordpixel']});
    return elementsOfDOM;
}

// -----------------------------------------------------------------------------
addJscolorClasses(makeJscWindowElemsArr_TEST());

// -----------------------------------------------------------------------------
changeGlobalCss();

