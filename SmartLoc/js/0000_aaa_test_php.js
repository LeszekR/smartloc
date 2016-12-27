function testPostgres() {
    ajaxGet(wynikZapytBazy, '/php/0000_aaa_test_postgres.php', false);
}
function wynikZapytBazy(tekst) {
    dajElemPoId("dialog_tresc").innerHTML = tekst;
    pokazDialog();
}

//------------------------------------------------------------------------------
function testWiadomMobil(tx) {
//    var jq = $.noConflict();
    var tx = $("#wiad_tekst").val();
    
    tx = tx.replace(" ", "");
    tx = tx.replace(/(\n)+/g, ",");
    tx = tx.split(",");
    var wiadomosc = {};
    var el;
    for (var i = 0; i < tx.length; i++) {
        el = tx[i].split(":");
        wiadomosc[el[0]] = el[1];
    }

    
    $.post("../php/0011_zapisz_pozycje.php",
        {
            t:Number(wiadomosc["t"]),
            c:Number(wiadomosc["c"]),
            x:Number(wiadomosc["x"]),
            y:Number(wiadomosc["y"]),
            w:wiadomosc["w"],
            i:Number(wiadomosc["i"]),
            z:wiadomosc["z"],
            p:wiadomosc["p"],
            n:Number(wiadomosc["n"]),
            s:wiadomosc["s"],
            k:wiadomosc["k"]
        },
        wynikZapytBazy);
}

