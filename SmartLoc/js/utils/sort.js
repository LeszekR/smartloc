var sortTime;
var sortColumn;
var sortAscDesc;
var sortFunc;

//------------------------------------------------------------------------------
function sortTrucks(e) {
    var naglowek = e.target.id;

    sortColumn = naglowek.replace("nag_", "").replace("td_", "");
    
    sortAscDesc = sortMem[actiView][naglowek];

    switch (sortColumn) {

        case "czas_dojazdu":
            var teraz = (new Date()).getTime();
            sortTime = Math.round(teraz / 1000 / 60);
            sortFunc = sortCzasDojazdu;
            break;

        case "wybierz":
            sortFunc = sortBool;
            break;

        default:
            sortFunc = sortTekst;
    }

    sortMem[actiView][naglowek] = -sortMem[actiView][naglowek];
    sortAscDescAll[actiView] = sortAscDesc;
    sortColumnAll[actiView] = sortColumn;
    sortFuncAll[actiView] = sortFunc;

    sortTruckTable();
}


//------------------------------------------------------------------------------
function sortTruckTable() {
    if (truckData.prop && truckData.prop.constructor !== Array)
//    if (truckData.constructor !== Array)
        return;
    
    truckData.sort(sortFunc);

    listBody.innerHTML = "";
    for (var i in truckData)
        listBody.appendChild(truckData[i]["wiersz"]);

    //    sortTrucksListeSamoch();
}


//------------------------------------------------------------------------------
function sortBool(wiersz_1, wiersz_2) {
    var tekst1 = wiersz_1[sortColumn];
    var tekst2 = wiersz_2[sortColumn];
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

    return wynik * sortAscDesc;
}


//------------------------------------------------------------------------------
function sortTekst(wiersz_1, wiersz_2) {

    var tekst1 = wiersz_1[sortColumn];
    var tekst2 = wiersz_2[sortColumn];

    if (tekst1 === "" && tekst2 === "")
        return 0;
    else if (tekst1 == "")
        return 1;
    else if (tekst2 == "")
        return -1;

    else {
        if (sortAscDesc == 1) {
            return tekst1.toLowerCase().localeCompare(tekst2.toLowerCase());
        }
        else {
            return tekst2.toLowerCase().localeCompare(tekst1.toLowerCase());
        }
    }
}

//------------------------------------------------------------------------------
function sortCzasDojazdu(wiersz_1, wiersz_2) {

    if (wiersz_1["status"] === "r" && wiersz_2["status"] === "r")
        wynik = 0;
    else if (wiersz_1["status"] === "r")
        wynik = 1;
    else if (wiersz_2["status"] === "r")
        wynik = -1;

    else {
        var alarm1 = alarmSpoznienia(wiersz_1, sortTime);
        var alarm2 = alarmSpoznienia(wiersz_2, sortTime);

        if (alarm1 !== alarm2) {
            wynik = alarm2 - alarm1;

        }
        else {
            var kol1 = wiersz_1["status"] === "p" ? "czas_do_zal" : "czas_do_rozl";
            var kol2 = wiersz_2["status"] === "p" ? "czas_do_zal" : "czas_do_rozl";

            if (sortAscDesc == 1)
                wynik = wiersz_1[kol1] - (wiersz_2[kol2]);
            else
                wynik = wiersz_2[kol2] - (wiersz_1[kol1]);
        }
    }

    return wynik * sortAscDesc;
}

////------------------------------------------------------------------------------
//function sortTrucksListeSamoch() {
////    var listBody = dajElemPoId("samoch_lista_body");
//    listBody.innerHTML = "";
//    for (var i in truckData)
//        listBody.appendChild(truckData[i]["wiersz"]);
//}


