// parametry sortowania
var sortMem = {
    nag_wybierz: 1,
    nag_ost_odpyt: 1,
    nag_nr_zlec_naszego: 1,
    nag_klient: 1,
    nag_nr_zlec_klienta: 1,
    nag_przewoznik: 1,
    nag_kierowca: 1,
    nag_sam_nr_rej: 1,
    nag_status: 1,
    nag_czas_dojazdu: 1,
    nag_spedytorzy: 1,
    nag_nowa_wiadom: 0,
    nag_tel_aktywny: 1,

    kolumna: "nr_zlec_naszego",
    kierunek: 1,
    teraz: 0
}

var currentSortFunc = sortTekst;

//------------------------------------------------------------------------------
function sortuj(e) {
    var naglowek = e.target.id;

    sortMem.kolumna = naglowek.replace("nag_","").replace("td_","");
    sortMem.kierunek = sortMem[naglowek];
    sortMem[naglowek] = -sortMem[naglowek];
    
    currentSortFunc = sortTekst; 
    if (sortMem.kolumna == "czas_dojazdu") {
    //==> WYMIENIĆ po testach
//        var teraz = Date.parse("Sep 29, 2016, 10:00");
        var teraz = (new Date()).getTime();
        sortMem.teraz = Math.round(teraz / 1000 / 60);
        currentSortFunc = sortCzasDojazdu;
    }
    
    refreshSorting();
}


//------------------------------------------------------------------------------
function refreshSorting(){
    dane_sam.sort(currentSortFunc);
    sortujListeSamoch();
}


//------------------------------------------------------------------------------
function sortTekst(wiersz_1, wiersz_2) {

    var tekst1 = wiersz_1[sortMem.kolumna];
    var tekst2 = wiersz_2[sortMem.kolumna];
    
    if (tekst1 === "" && tekst2 === "")
        return 0;
    else if (tekst1 == "")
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
    
    if (wiersz_1["status"] === "r" && wiersz_2["status"] === "r")
        return 0;
    else if (wiersz_1["status"] === "r")
        return 1;
    else if (wiersz_2["status"] === "r")
        return -1;
    
    else {
        var alarm1 = alarmSpoznienia(wiersz_1, sortMem.teraz);
        var alarm2 = alarmSpoznienia(wiersz_2, sortMem.teraz);
        
        if (alarm1 !== alarm2) {
            return alarm2 - alarm1;
        
        } else {
            var kol1 = wiersz_1["status"] === "p" ? "czas_do_zal" : "czas_do_rozl";
            var kol2 = wiersz_2["status"] === "p" ? "czas_do_zal" : "czas_do_rozl";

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


