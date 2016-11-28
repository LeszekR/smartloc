function sortuj(e) {
    var naglowek = e.target.id;

    sortMem.kolumna = naglowek.replace("nag_","").replace("td_","");
    sortMem.kierunek = sortMem[naglowek];
    sortMem[naglowek] = -sortMem[naglowek];
    
    var sortFunc = sortTekst; 
    if (sortMem.kolumna == "czas_dojazdu") {
    //==> WYMIENIĆ po testach
    //    var teraz = (new Date()).getTime();
        var teraz = Date.parse("Sep 29, 2016, 10:00");
    //==<
        sortMem.teraz = Math.round(teraz / 1000 / 60);
        sortFunc = sortCzasDojazdu;
    }
    
    dane_sam.sort(sortFunc);
    sortujListeSamoch();
}

//------------------------------------------------------------------------------
function sortTekst(wiersz_1, wiersz_2) {

    var tekst1 = wiersz_1[sortMem.kolumna];
    var tekst2 = wiersz_2[sortMem.kolumna];
    
    if (tekst1 == "")
        return 1;
    else if (tekst2 == "")
        return -1;
    
    else {
        if (sortMem.kierunek == 1) {
            return tekst1.toLowerCase().localeCompare(tekst2.toLowerCase());
        } else {
            return tekst2.toLowerCase().localeCompare(tekst1.toLowerCase());
        }
    }
}

//------------------------------------------------------------------------------
function sortCzasDojazdu(wiersz_1, wiersz_2) {
    
    if (wiersz_1["status"] == "r")
        return 1;
    else if (wiersz_2["status"] == "r")
        return -1;
    
    else {
        var alarm1 = alarmSpoznienia(wiersz_1, sortMem.teraz);
        var alarm2 = alarmSpoznienia(wiersz_2, sortMem.teraz);
        
        if (alarm1 != alarm2) {
            return alarm2 - alarm1;
        
        } else {
            var kol1 = wiersz_1["status"] == "p" ? "czas_do_zal" : "czas_do_rozl";
            var kol2 = wiersz_2["status"] == "p" ? "czas_do_zal" : "czas_do_rozl";

            if (sortMem.kierunek == 1)
                return wiersz_1[kol1] - (wiersz_2[kol2]);
            else
                return wiersz_2[kol2] - (wiersz_1[kol1]);
        }
    }
}

//------------------------------------------------------------------------------
function sortujListeSamoch() {
    var listaBody = dajElemPoId("samoch_lista_body");
    listaBody.innerHTML = "";
    for (var i in dane_sam) 
        listaBody.appendChild(dane_sam[i]["wiersz"]);
}


