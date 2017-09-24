//var actionYes;
//var actionNo;

//------------------------------------------------------------------------------
//function dialog(tx, centruj = true, przycisk = true, x, y) {
function dialog(tx, centruj, buttonParams, x, y) {


    if (tx === '' || tx === undefined)
        return;

    if (x === undefined || y === undefined) {

        var txDlugosc = tx.length;
        var dlugMax = 1500;

        var nLinii = tx.split('<br>').length;
        var nMaxLinii = 20;

        var proporcja = Math.max(nLinii / nMaxLinii, txDlugosc / dlugMax);
        var xMin = 30, yMin = 25, xMax = 90, yMax = 85;

        x = 90 * proporcja;
        y = 75 * proporcja;

        if (x < xMin) {
            x = xMin;
            y = yMin;
        }
        else if (x > xMax) {
            x = xMax;
            y = yMax;
        }
    }

    var di = dajElemPoId("okno_dialog");
    var tresc = $("#dialog_tresc");
    var tekst = $("#dialog_tekst");
    var przyc = $("#dialog_przyc");

    var docSzer = document.body.clientWidth;
    var docWys = document.body.clientHeight;

    var szer = x / 100 * docSzer;
    var wys = y / 100 * docWys;
    var jedn = parseFloat(getComputedStyle(di).fontSize);

    $(di).css({
        width: szer + "px",
        height: wys + "px",
        position: 'fixed',
        padding: jedn + "px",
        overflow: 'hidden'
    });

    $(tresc).css({
        width: (szer) + "px",
        height: (wys - 2.5 * jedn) + "px",
        'max-width': (szer) + "px",
        'max-height': (wys - 2.5 * jedn) + "px",
        'display': 'table-cell',
        'text-align': 'center',
        'vertical-align': 'middle',
        overflow: 'auto'
    });

    $(przyc).css({
        width: (szer) + "px",
        height: (1.5 * jedn) + "px",
        "margin-top": jedn + "px"
    });


    if (centruj === undefined || centruj === true)
        $(tekst).css({
            'max-width': (szer) + "px",
            'max-height': (wys - 2.5 * jedn) + "px",
            'display': 'inline-block',
            'text-align': 'center',
            'vertical-align': 'middle',
            'word-wrap': 'break-word'
        });
    else
        $(tekst).css({
            'max-width': (szer) + "px",
            'max-height': (wys - 2.5 * jedn) + "px",
            'display': 'inline-block',
            'word-wrap': 'break-word'
        });



    $(tekst).html(tx);


    // dialog buttons and their actions
    if (buttonParams === undefined)
        ukryjElement("dialog_przyc");

    else if (buttonParams.type === 'ok')
        pokazElement("dialog_przyc,prz_dialog_ok");

    else if (buttonParams.type === 'yes-no') {
        ukryjElement("prz_dialog_ok");
        pokazElement("dialog_przyc,prz_dialog_yes,prz_dialog_no");
        setButAction('prz_dialog_yes', buttonParams.actYes);
    }

    pokazDialog();
}

//------------------------------------------------------------------------------
function setButAction(button, action) {
    var but = dajElemPoId(button);
    var butClone = but.cloneNode(true);
    but.parentNode.replaceChild(butClone, but);
    butClone.addEventListener('click', action);
}
