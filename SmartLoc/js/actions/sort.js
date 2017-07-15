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

var sortFunc = sortTekst;
var sortFunctions = {
    currentOrders: [],
    closedOrders: []
}

//------------------------------------------------------------------------------
function sortuj(e) {
    var naglowek = e.target.id;

    sortMem.kolumna = naglowek.replace("nag_", "").replace("td_", "");
    sortMem.kierunek = sortMem[naglowek];
    sortMem[naglowek] = -sortMem[naglowek];

    switch (sortMem.kolumna) {

        case "czas_dojazdu":
            var teraz = (new Date()).getTime();
            sortMem.teraz = Math.round(teraz / 1000 / 60);
            sortFunc = sortCzasDojazdu;
            break;

        case "wybierz":
            sortFunc = sortBool;
            break;

        default:
            sortFunc = sortTekst;
    }

    sortFunctions[activeView] = sortFunc;
    refreshSorting();
}


//------------------------------------------------------------------------------
function refreshSorting() {
    dane_sam.sort(sortFunc);
    sortujListeSamoch();
}


//------------------------------------------------------------------------------
function sortBool(wiersz_1, wiersz_2) {
    var tekst1 = wiersz_1[sortMem.kolumna];
    var tekst2 = wiersz_2[sortMem.kolumna];
    var wynik;

    if (tekst1 === undefined && tekst2 === undefined)
        wynik = 0;
    else if (tekst1 === undefined)
        wynik = -1;
    else if (tekst2 === undefined)
        wynik = 1;
    else if (tekst1 === tekst2)
        wynik = 0;
    else if (tekst1 === true && tekst2 === false)
        wynik = 1;
    else
        wynik = -1;

    return wynik * sortMem.kierunek;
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
        }
        else {
            return tekst2.toLowerCase().localeCompare(tekst1.toLowerCase());
        }
    }
}

//------------------------------------------------------------------------------
function sortCzasDojazdu(wiersz_1, wiersz_2) {

    var wynnik;

    if (wiersz_1["status"] === "r" && wiersz_2["status"] === "r")
        wynik = 0;
    else if (wiersz_1["status"] === "r")
        wynik = 1;
    else if (wiersz_2["status"] === "r")
        wynik = -1;

    else {
        var alarm1 = alarmSpoznienia(wiersz_1, sortMem.teraz);
        var alarm2 = alarmSpoznienia(wiersz_2, sortMem.teraz);

        if (alarm1 !== alarm2) {
            wynik = alarm2 - alarm1;

        }
        else {
            var kol1 = wiersz_1["status"] === "p" ? "czas_do_zal" : "czas_do_rozl";
            var kol2 = wiersz_2["status"] === "p" ? "czas_do_zal" : "czas_do_rozl";

            if (sortMem.kierunek == 1)
                wynik = wiersz_1[kol1] - (wiersz_2[kol2]);
            else
                wynik = wiersz_2[kol2] - (wiersz_1[kol1]);
        }
    }

    return wynik * sortMem.kierunek;
}

//------------------------------------------------------------------------------
function sortujListeSamoch() {
//    var listaBody = dajElemPoId("samoch_lista_body");
    listaBody.innerHTML = "";
    for (var i in dane_sam)
        listaBody.appendChild(dane_sam[i]["wiersz"]);
}


