//"use strict"


//==============================================================================
function initTruckList() {

    listBodyAll['currentOrders'] = newNode("tbody", ["id", "samoch_lista_body"], ["class", "lista_body"]);
    listBodyAll['closedOrders'] = newNode("tbody", ["id", "samoch_lista_body"], ["class", "lista_body"]);
    listBodyAll['unassignedOrders'] = newNode("tbody", ["id", "zlec_lista_body"], ["class", "lista_body"]);
    listBody = listBodyAll['currentOrders'];

    var lista = document.getElementById("samoch_lista");
    lista.innerHTML = "";
    lista.appendChild(listBody);

    showTruckMap();
    makeTruckList();
    activateView("currentOrders");
}

//------------------------------------------------------------------------------
function makeTruckList() {

    // zapamiętanie starych danych dla porównania z nowymi po ich otrzymaniu
    var oldTruckData = truckDataArr;

    // pobranie danych
    switch (actiView) {
        case "currentOrders":
            dajSamochody();
            break;
        case "closedOrders":
            dajZlecZamkn();
            break;
    }

    // odświeżenie oraz / lub odbudowanie listy zleceń i samochodów
    if (oldTruckData === truckDataArr)
        refreshTrucksList(false);

    else {
        mergeArrays(oldTruckData, truckDataArr,
                'nr_zlec_naszego,sam_nr_rej',
                newTruck, truckDeleted, truckModified,
                true);

        refreshTrucksList(true);
        sortTruckTable();
        refreshFiltering();
    }
}

//------------------------------------------------------------------------------
function refreshTrucksList(rebuild) {

    var teraz = Math.round((new Date()).getTime() / 1000);
    var czasOdpyt, i;

    for (i = 0; i < truckDataArr.length; i++) {

        czasOdpyt = truckDataArr[i]["ost_odpyt"];
        if (czasOdpyt !== '')
            czasOdpyt = dajCzasTxt((teraz - parseInt(czasOdpyt)), 's');

        if (rebuild)
            htmlWierszSamochod(truckDataArr[i], czasOdpyt);
        else
            dajDzieckoPoKlasie(truckDataArr[i]["wiersz"], ["td_ost_odpyt", "div_ost_odpyt"]).innerHTML = czasOdpyt;
    }
    ustawKolory(teraz);

    // Wyświetlenie znaczników samochodów na mapie

    // JS nie zarejestruje tego samego listenera drugi raz - nie trzeba się tym martwić
    if (rebuild) {
        addActionsCommon("listaSamochodow");
        addActions("listaSamochodow");
        truckMapMarkerManager.centerAllMarkers();
    }
}

//------------------------------------------------------------------------------
function newTruck(truckDataArr, index) {

    var wiersz = truckDataArr["wiersz"];

    if (wiersz === undefined) {
        wiersz = newNode("tr", ["id", "wiersz_" + index]);
        $(wiersz).data("dane_samochodu", truckDataArr);
        $(wiersz).data("newRow", true);
        truckDataArr["wiersz"] = wiersz;
        truckDataArr["wybierz"] = false;

        $("#samoch_lista_body").append(wiersz);
    }
    addCarOntoMap(truckDataArr);
}

//------------------------------------------------------------------------------
function truckDeleted(truck) {
//    if (truck === null)
//        return;
    $(truck.wiersz).remove();
    deleteCarFromMap(truck);
}

//------------------------------------------------------------------------------
function truckModified(oldData, newData) {
    $(newData.wiersz).data = newData;
    if (newData.ost_poz_y != oldData.ost_poz_y || newData.ost_poz_y != oldData.ost_poz_y)
        refreshCarOnMap(newData);
}

//------------------------------------------------------------------------------
function wstawTekst(wrsz, newRow, classId, tekst) {
    if (tekst.indexOf("(0)") > -1)
        tekst = '';
    tekst = tekst.replace('undefined', '');
    if (newRow) {
        var pole = "";
        pole += "<td class=\"" + classId + "\">";
        pole += "</td>\n";

        $(wrsz).append(pole);
    }
    $("." + classId, $(wrsz)).html(tekst);
}

//------------------------------------------------------------------------------
function wstawPoleKolor(wrsz, newRow, classId, tekst) {
    if (newRow) {
        var pole = "";
        pole += "<td  class=\"td_" + classId + "\">";
        pole += "<div class=\"div_" + classId + "\">";
        pole += "</div></td>\n";

        $(wrsz).append(pole);
    }
    $(".div_" + classId, $(wrsz)).html(tekst);
}

//------------------------------------------------------------------------------
function wstawChkb(wrsz, newRow, classId) {
    if (newRow) {
        var chk = "";
        chk += "<td  class=\"td_" + classId + "\">";
        chk += "<div class=\"div_" + classId + "\">";
        chk += "<input class=\"" + classId + "\" type=\"checkbox\"></input>";
        chk += "</div></td>\n";

        $(wrsz).append(chk);
    }
}

//------------------------------------------------------------------------------
function ustawKolory(teraz) {

    var wiersz, pole, czasOdpytania;

    for (var i = 0; i < truckDataArr.length; i++) {

        wiersz = dajElemPoId(truckDataArr[i].wiersz.id);

        // sygnalizacja, że dawno nie odpytano pozycji
        pole = dajDzieckoPoKlasie(wiersz, ["td_ost_odpyt", "div_ost_odpyt"]);
        czasOdpytania = truckDataArr[i]["ost_odpyt"];

        if (czasOdpytania == '') {
            pole.classList.remove("ostrzezenie");
            pole.classList.add("alarm");
        }
        else if (czasOdpytania < teraz - godz_od_odpyt_czerwony - min_od_odpyt_czerwony) {
            pole.classList.remove("ostrzezenie");
            pole.classList.add("alarm");
        }
        else if (czasOdpytania < teraz - godz_od_odpyt_zolty - min_od_odpyt_zolty) {
            pole.classList.add("ostrzezenie");
            pole.classList.remove("alarm");
        }
        else {
            pole.classList.remove("ostrzezenie");
            pole.classList.remove("alarm");
        }

        // informacja o nie odczytanej wiadomości
        pole = dajDzieckoPoKlasie(wiersz, ["td_nowa_wiadom", "div_nowa_wiadom"]);

        if (truckDataArr[i]["nowa_wiadom"] == "1")
            pole.classList.add("jestOk");
        else
            pole.classList.remove("jestOk");


        // ostrzeżenie przed możliwym spóźnieniem
        pole = dajDzieckoPoKlasie(wiersz, ["td_czas_dojazdu", "div_czas_dojazdu"]);
        let alarm = alarmSpoznienia(truckDataArr[i], teraz);

        if (alarm == 2) {
            pole.classList.remove("ostrzezenie");
            pole.classList.add("alarm");
        }
        else if (alarm == 1) {
            pole.classList.add("ostrzezenie");
            pole.classList.remove("alarm");
        }
        else {
            pole.classList.remove("ostrzezenie");
            pole.classList.remove("alarm");
        }

        // ostrzeżenie, że kierowca ma wyłączoną aplikację na smartfonie
        pole = dajDzieckoPoKlasie(wiersz, ["td_tel_aktywny", "div_tel_aktywny"]);
        var akt = truckDataArr[i]["tel_aktywny"];

        if (akt == 'aktywny') {
            pole.classList.add("jestOk");
            pole.classList.remove("alarm");
        }
        else {
            pole.classList.add("alarm");
            pole.classList.remove("jestOk");
        }
    }
}

//------------------------------------------------------------------------------
function alarmSpoznienia(wrsz, teraz) {

    var czasy = czasDojazduNastMiejsce(wrsz, true);
    var termin = czasy[0];
    var czasDojazdu = czasy[1];

    if (czasDojazdu === undefined)
        return 2;
    else if (teraz + czasDojazdu + czas_dojazdu_czerwony > termin)
        return 2;
    else if (teraz + czasDojazdu + czas_dojazdu_zolty > termin)
        return 1;
    else
        return 0;
}

//------------------------------------------------------------------------------
// szacowany przez Google czas dojazdu do miejsca zał lub rozł (zależnie od statusu)
// zakładam, że czas zostanie pobrany z Google Maps w minutach
function czasDojazduNastMiejsce(wrsz, terminOrazCzas) {

    var status = wrsz["status"];

    var termin, czasDojazdu;

    // TODO ==> ZMIENIĆ: z danych próbnych w JSON na faktyczne przeliczanie czasu dojazdu z Google Maps
    // TODO ==> pobierać następne miejsce załadunku / rozładunku i liczyć czas do niego
    if (status == "p") {
        termin = wrsz["zalad_termin"];
        czasDojazdu = 1000;
    }
    else if (status == "z") {
        //        czasDojazdu = wrsz["czas_do_rozl"];
        czasDojazdu = 2000;
    }

    if (terminOrazCzas)
        return [termin, czasDojazdu];
    else
        return czasDojazdu;
}

//------------------------------------------------------------------------------
// pobiera czas w minutach - zwraca string ""gg:mm"
function dajCzasTxt(czas, jednostka) {

    if (czas === undefined || czas === '')
        return '';

    else {

        switch (jednostka) {
            case 's':
                czas = czas / 60 | 0;
                break;

            case 'ms':
                czas = czas / 60000 | 0;
                break;
        }

        var czasMin = czas % 60;
        var czasGodz = (czas - czasMin) / 60;

        czasGodz = czasGodz.toString();
        czasMin = czasMin.toString();

        if (czasGodz.length < 2)
            czasGodz = "0" + czasGodz;

        if (czasMin.length < 2)
            czasMin = "0" + czasMin;

        return czasGodz + ":" + czasMin;

    }
}
