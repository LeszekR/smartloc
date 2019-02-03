function makeElementArr_TEST() {
    let elementsOfDOM = [];
    
    elementsOfDOM.push({id: "top_bar",
                        params: ['okno_backcolor',
                                'gruby_bordpixel',
                                'okno_bordcolor',
                                'gruby_bordpixel',
                                'okno_bordcolor']});
    elementsOfDOM.push({id: "tab_row",
                        params: ['row_back_backhover',
                                'alarm_back_backcolor',
                                'warn_back_backcolor']});
    elementsOfDOM.push({id: "button2",
                        params: ['butt_back_backcolor',
                                'butt_front_frntcolor',
                                'butt_bord_bordcolor',
                                'butt_back_backhover',
                                'butt_front_frnthover',
                                'butt_back_backactive',
                                'butt_front_frntactive',
                                'cienki_bordpixel']});
    return elementsOfDOM;
}

// -----------------------------------------------------------------------------
var cssColorValues = {
    okno_backcolor: 'green',
    butt_back_backactive: 'yellow',
    butt_back_backcolor: 'lightblue',
    butt_back_backhover: 'blue',
    butt_bord_bordcolor: 'gray',
    butt_front_frntactive: 'red',
    butt_front_frntcolor: 'blue',
    butt_front_frnthover: 'yellow',
    okno_bordcolor: 'gray',
    cienki_bordpixel: '1px solid',
    gruby_bordpixel: '2px solid',
    row_back_backhover: 'lightgreen',
    warn_back_backcolor: 'yellow',
    alarm_back_backcolor: 'red'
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
    background-color: okno_backcolor;\n\
    border-top: gruby_bordpixel okno_bordcolor;\n\
    border-bottom: gruby_bordpixel okno_bordcolor;\n\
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
    border-bottom: gruby_bordpixel butt_bord_bordcolor;\n\
} \n\
.row {\n\
    display: block;\n\
    width: 100%;\n\
    height: 25px;\n\
    border-bottom: cienki_bordpixel butt_bord_bordcolor;\n\
}\n\
.row:hover {\n\
    background-color: row_back_backhover;\n\
}\n\
.butt {\n\
/*    position: static;\n\
    display: inline;*/\n\
    width: 150px;\n\
    height: 30px;\n\
    background-color: butt_back_backcolor;\n\
    color: butt_front_frntcolor;\n\
    border: cienki_bordpixel butt_bord_bordcolor;\n\
    font-weight: bold;\n\
}\n\
.butt:hover {\n\
    background-color: butt_back_backhover;\n\
    color: butt_front_frnthover;\n\
}\n\
.butt:active {\n\
    background-color: butt_back_backactive;\n\
    color: butt_front_frntactive;   \n\
}\n\
.alarm {\n\
    background-color: alarm_back_backcolor;\n\
}\n\
.warning {\n\
    background-color: warn_back_backcolor;\n\
}\n\
#top_bar { top: 0;}\n\
#bottom_bar { bottom: 0;}\n\
";