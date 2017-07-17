var listaBody;
var bodyOrders = {
    currentOrders: null,
    closedOrders: null
}

var dane_sam = [];
var dane_sam_wszystkie = {
    currentOrders: [],
    closedOrders: []
}

var dane_zlec = [];



//==============================================================================
function initTruckList() {

    bodyOrders['currentOrders'] = newNode("tbody", ["id", "samoch_lista_body"], ["class", "lista_body"]);
    bodyOrders['closedOrders'] = newNode("tbody", ["id", "samoch_lista_body"], ["class", "lista_body"]);
    listaBody = bodyOrders['currentOrders'];

    var lista = document.getElementById("samoch_lista");
    lista.innerHTML = "";
    lista.appendChild(listaBody);

    makeTruckList();
    activateTimer("currentOrders");
}

//------------------------------------------------------------------------------
function switchOrdersView() {

    // przestawienie zmiennych na aktualny widok
//    dane_sam = dane_sam_wszystkie[activeView];
    sortFunc = sortFunctions[activeView];
    filtryAktualne = filters[activeView];
    kolumna = filtColumn[activeView];

    // wymiana węzła DOM listy samochodów na wezeł z żądanym widokiem 
    // węzeł niewidoczny będzie tymczasem czekał w pamięci
    var lista = document.getElementById("samoch_lista");
    lista.removeChild(listaBody)
    listaBody = bodyOrders[activeView];
    lista.appendChild(listaBody);
}

//------------------------------------------------------------------------------
function makeTruckList() {

    // zapamiętanie starych danych dla porównania z nowymi po ich otrzymaniu
//    var old_dane_sam = dane_sam_wszystkie[activeView];
    var old_dane_sam = dane_sam;

    // pobranie danych
    switch (activeView) {
        case "currentOrders":
            dajSamochody();
            break;
        case "closedOrders":
            dajZlecZamkn();
            break;
    }

    // odświeżenie oraz / lub odbudowanie listy zleceń i samochodów
//    if (old_dane_sam === dane_sam_wszystkie[activeView])
    if (old_dane_sam === dane_sam)
        refreshTrucksList(false);

    else {
//        dane_sam = dane_sam_wszystkie[activeView];
        mergeArrays(old_dane_sam, dane_sam,
                'nr_zlec_naszego,sam_nr_rej',
                newTruck, truckDeleted, truckModified,
                true);

        refreshTrucksList(true);
        refreshSorting();
        refreshFiltering();
    }
}

//------------------------------------------------------------------------------
function refreshTrucksList(rebuild) {

    var teraz = Math.round((new Date()).getTime() / 1000);
    var czasOdpyt;

    for (i = 0; i < dane_sam.length; i++) {

        czasOdpyt = dane_sam[i]["ost_odpyt"];
        if (czasOdpyt !== '')
            czasOdpyt = dajCzasTxt((teraz - parseInt(czasOdpyt)), 's');

        if (rebuild)
            htmlWierszSamochod(dane_sam[i], czasOdpyt);
        else
            dajDzieckoPoKlasie(dane_sam[i]["wiersz"], ["td_ost_odpyt", "div_ost_odpyt"]).innerHTML = czasOdpyt;
    }
    ustawKolory(teraz);

    showTruckMap();

    // JS nie zarejestruje tego samego listenera drugi raz - nie trzeba się tym martwić
    if (rebuild) {
        addActionsCommon("listaSamochodow");
        addActions("listaSamochodow");
    }
}

//------------------------------------------------------------------------------
function newTruck(truckData, index) {

    var wiersz = truckData["wiersz"];

    if (wiersz === undefined) {
        wiersz = newNode("tr", ["id", "wiersz_" + index]);
        $(wiersz).data("dane_samochodu", truckData);
        $(wiersz).data("newRow", true);
        truckData["wiersz"] = wiersz;
        truckData["wybierz"] = false;

        $("#samoch_lista_body").append(wiersz);
    }
    addCarOntoMap(truckData);
}

//------------------------------------------------------------------------------
function truckDeleted(truckData) {
    $(truckData.wiersz).remove();
    deleteCarFromMap(truckData);
}

//------------------------------------------------------------------------------
function truckModified(oldData, newData) {
    if (newData.ost_poz_y != oldData.ost_poz_y || newData.ost_poz_y != oldData.ost_poz_y)
        refreshCarOnMap(newData);
}

//------------------------------------------------------------------------------
function wstawTekst(wrsz, newRow, id, tekst) {
    if (tekst.indexOf("(0)") > -1)
        tekst = '';
    tekst = tekst.replace('undefined', '');
    if (newRow) {
        var pole = "";
        pole += "<td class=\"" + id + "\">";
        pole += "</td>\n";

        $(wrsz).append(pole);
    }
    $("." + id, $(wrsz)).html(tekst);
}

//------------------------------------------------------------------------------
function wstawPoleKolor(wrsz, newRow, id, tekst) {
    if (newRow) {
        var pole = "";
        pole += "<td  class=\"td_" + id + "\">";
        pole += "<div class=\"div_" + id + "\">";
        pole += "</div></td>\n";

        $(wrsz).append(pole);
    }
    $(".div_" + id, $(wrsz)).html(tekst);
}

//------------------------------------------------------------------------------
function wstawChkb(wrsz, newRow, id) {
    if (newRow) {
        var chk = "";
        chk += "<td  class=\"td_" + id + "\">";
        chk += "<div class=\"div_" + id + "\">";
        chk += "<input class=\"" + id + "\" type=\"checkbox\"></input>";
        chk += "</div></td>\n";

        $(wrsz).append(chk);
    }
}

//------------------------------------------------------------------------------
function ustawKolory(teraz) {

    var wiersz, pole, czasOdpytania;

    for (var i = 0; i < dane_sam.length; i++) {

        wiersz = dajElemPoId("wiersz_" + i);

        // sygnalizacja, że dawno nie odpytano pozycji
        pole = dajDzieckoPoKlasie(wiersz, ["td_ost_odpyt", "div_ost_odpyt"]);
        czasOdpytania = dane_sam[i]["ost_odpyt"];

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

        if (dane_sam[i]["nowa_wiadom"] == "1")
            pole.classList.add("jestOk");
        else
            pole.classList.remove("jestOk");


        // ostrzeżenie przed możliwym spóźnieniem
        pole = dajDzieckoPoKlasie(wiersz, ["td_czas_dojazdu", "div_czas_dojazdu"]);
        alarm = alarmSpoznienia(dane_sam[i], teraz);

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
        var akt = dane_sam[i]["tel_aktywny"];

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
        wartosc = wrsz["rozlad_termin"];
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
