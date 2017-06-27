//------------------------------------------------------------------------------
function dialog(tekst, x, y, centruj) {

    if (tekst === '')
        return;


    if (x === undefined)
        x = 80;
    if (y === undefined)
        y = 80;
    if (centruj === undefined)
        centruj = false;

    var di = dajElemPoId("okno_dialog");
    var tresc = $("#dialog_tresc");
    var przyc = $("#dialog_przyc");

    var szer = x / 100 * $(document).width();
    var wys = y / 100 * $(document).height();
    var jedn = parseFloat(getComputedStyle(di).fontSize);

    $(di).css({
        width: szer + "px",
        height: wys + "px",
        left: (100 - x) / 2 + "%",
        top: (100 - y) / 2 + "%",
        padding: jedn + "px"
    });

    $(tresc).css({
        width: (szer ) + "px",
        height: (wys - 2.5 * jedn) + "px"
    });

    $(przyc).css({
        width: (szer ) + "px",
        height: (1.5 * jedn) + "px",
        "margin-top": jedn + "px"
    });


    if (centruj)
        $(tresc).css({'text-align': 'center', 'vertical_align': 'center'});

    $(tresc).html(tekst);
    
    
    pokazDialog();
}
