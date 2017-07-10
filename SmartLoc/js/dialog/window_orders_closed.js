function initOrdersClosed() {

    var jedn = parseFloat(getComputedStyle(dajElemPoId('okno_zlec_zamkn')).fontSize);
    var x = (document.body.clientWidth - 26 * jedn) / 2;
    var y = (document.body.clientHeight - wys_zlec_zamkn * jedn - 2 * jedn) / 2;

    $('#okno_zlec_zamkn').css({
        width:      "25rem",
        height:     wys_zlec_zamkn + "rem",
        position:   'fixed',
        left:       x + "px",
        top:        y + "px",
        padding:    jedn + "px",
        overflow:   'hidden'
    });
}