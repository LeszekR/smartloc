//------------------------------------------------------------------------------
function pokazPrzebiegZlecenia(e) {
    wczytaj(function () {
        wierszWybrany = e.target.parentNode;
        currentOrderId = dajNrZlecenia(e);
        showRoute();
//        initRouteView(currentOrderId);
    });
}

////------------------------------------------------------------------------------
//function initRouteView(orderId) {
//    dajPozycjeAll(orderId, false);
//    dajAdresy(orderId, false);
//    dajWiadomosci(orderId, false);
//
//    showRouteMap(orderId);
//    tworzListeWiadomosci(orderId);
//    pokazGeofencing(orderId, false);
//}

//------------------------------------------------------------------------------
//function refreshRouteView(orderId) {
function refreshRouteView() {

    var posChanged = refreshData(routeData, 'dane_poz', dajPozycjeAll, 'id', null, null, null, false)
    var adrChanged = refreshData(routeData, 'dane_adr', dajWiadomosci, 'id', newRouteAddress, null, routeAddressUpdate, false);
    var msgChanged = refreshData(routeData, 'dane_wiad', dajAdresy, 'id_wiad', newMessage, null, messageUpdated, true);

    if (msgChanged)
        tworzListeWiadomosci();

    if (posChanged || adrChanged || msgChanged) {
        showRouteMap();
        pokazGeofencing(true);
    }



//    var old_routeData['dane_poz'] = routeData['dane_poz'];
//    dajPozycjeAll(currentOrderId);
////    dajPozycjeAll(orderId, true);
//
//    if (old_routeData['dane_poz'] === routeData['dane_poz'])
//        return;
//
////    var locationsDataDelta = mergeArrays(old_routeData['dane_poz'], routeData['dane_poz'], 'id', null, null, null, false, {});
//    var locationsDataDelta = mergeArrays(old_routeData['dane_poz'], routeData['dane_poz'], 'id', null, null, null, false);
//
//    // Były zmiany - trzeba wszystko odświeżyć
//    if (!isDeltaEmpty(locationsDataDelta)) {
//
//        var old_routeData['dane_adr'] = routeData['dane_adr'];
//        dajAdresy(currentOrderId);
//        if (old_routeData['dane_adr'] !== routeData['dane_adr'])
//            mergeArrays(old_routeData['dane_wiad'], routeData['dane_wiad'], 'id_wiad', newMessage, null, messageUpdated, true);
////            mergeArrays(old_routeData['dane_wiad'], routeData['dane_wiad'], 'id_wiad', newMessage, null, messageUpdated, true, {});
//
//        var old_routeData['dane_wiad'] = routeData['dane_wiad'];
//        dajWiadomosci(currentOrderId);
//        if (old_routeData['dane_wiad'] !== routeData['dane_wiad']) {
//            mergeArrays(old_routeData['dane_adr'], routeData['dane_adr'], 'id', newRouteAddress, null, routeAddressUpdate, false);
//            tworzListeWiadomosci();
////            mergeArrays(old_routeData['dane_adr'], routeData['dane_adr'], 'id', newRouteAddress, null, routeAddressUpdate, false, {});
//        }
////        refreshRouteMap(currentOrderId, locationsDataDelta);
////        drawRoute();
//        showRouteMap();
//        pokazGeofencing(true);
//    }
}

//------------------------------------------------------------------------------
function dajPozycje(nr_pozycji) {
    var pozycja;
    for (var i in routeData['dane_poz']) {
        pozycja = routeData['dane_poz'][i];
        if (pozycja.id == nr_pozycji)
            return pozycja;
    }
    return null;
}

//------------------------------------------------------------------------------
function tworzListeWiadomosci() {
    
    var dane_wiad = routeData['dane_wiad'];

    // usunięcie poprzednich wiadoości
    document.getElementById("wiadom_lista").innerHTML = "";

    // pobranie zlecenia wybranego z listy przez użytkownika
    var zlec;
    for (var i = 0; i < dane_sam.length; i++) {
        zlec = dane_sam[i];
        if (zlec["nr_zlec_naszego"] == currentOrderId)
            break;
    }

    // pobranie miejsc i terminów załadunku i rozładunku
    var zalad = "";
    var rozlad = "";
    if (routeData['dane_adr'] !== "") {
        routeData['dane_adr'].forEach(function (miejsce) {
            if (miejsce["zal_rozl"] == "zal")
                zalad = zalad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
            else
                rozlad = rozlad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
        });
    }
    zalad.slice(1, zalad.length - 4);
    rozlad.slice(1, rozlad.length - 4);
    var zalad_termin = zlec["zalad_termin"];
    var rozlad_termin = zlec["rozlad_termin"];

    // wstawienie danych zlecenia do nagłówków wiadomości
    htmlWiadomosci(zlec, currentOrderId, zalad_termin, rozlad_termin, zalad, rozlad);

    // utworzenie elementów DOM dla wszystkich wiadomości
    for (var i = 0; i < dane_wiad.length; i++)
        newMessage(dane_wiad[i], i);

    // wstawienie opisów
    wstawOpisyElementu(wiadom_lista);

    // actions
    addActions("listaWiadomosci");
    $("#wiadom_lista").on("scroll", onMessagesScroll);
    onMessagesScroll();
}

//------------------------------------------------------------------------------
function newMessage(w, i) {
    var kierunek;
    var autor;
    var zdjecie;
    var n_czas, o_czas, c_czas;
    var o_tlo, c_tlo;
    var czerwona = " alarm";

    // wiadomość do/od kierowcy, autor wiadomości
    kierunek = w.od_kier == 0 ? "wiadom_wych" : "wiadom_przych";
    autor = w.nadaw;
    zdjecie = w.plik;

    // pobranie czasów nadania, odbioru, przeczytania wiadomości
    n_czas = dajTekstDatyPozycji(w.n_poz);
    o_czas = dajTekstDatyPozycji(w.o_poz);
    c_czas = dajTekstDatyPozycji(w.c_poz);
    o_tlo = (o_czas === "" ? czerwona : "");
    c_tlo = (c_czas === "" ? czerwona : "");


    // utworzenie pojedynczej wiadomości

    // czasy i autor wiadomości - wchodzą przez float:right dlatego odwrotna kolejność
    var divPrzeczytana = newNode("div", ["class", "wiadom_czasy" + c_tlo + " czas_c"]);
    var hPrzeczytanaTx = newNode("h5", ["data-tx", "przeczytana"]);
    var hPrzeczytanaCzas = newNode("h4", ["class", "wiad_czas_tx"]);
    hPrzeczytanaCzas.innerHTML = c_czas;
    dodajWezly(divPrzeczytana, hPrzeczytanaTx, hPrzeczytanaCzas);

    var divOdebrana = newNode("div", ["class", "wiadom_czasy" + o_tlo + " czas_o"]);
    var hOdebranaTx = newNode("h5", ["data-tx", "odebrana"]);
    var hOdebranaCzas = newNode("h4", ["class", "wiad_czas_tx"]);
    hOdebranaCzas.innerHTML = o_czas;
    dodajWezly(divOdebrana, hOdebranaTx, hOdebranaCzas);

    var divNadana = newNode("div", ["class", "wiadom_czasy czas_n"]);
    var hNadanaTx = newNode("h5", ["data-tx", "nadana"]);
    var hNadanaCzas = newNode("h4", ["class", "wiad_czas_tx"]);
    hNadanaCzas.innerHTML = n_czas;
    dodajWezly(divNadana, hNadanaTx, hNadanaCzas);

    var divAutor = newNode("div", ["class", "wiadom_autor"]);
    var hAutorTx = newNode("h5", ["data-tx", "autor"]);
    var hAutorAutor = newNode("h4", ["class", "wiad_autor_tx"]);
    hAutorAutor.innerHTML = autor;
    dodajWezly(divAutor, hAutorTx, hAutorAutor);

    var divWiadomInfo = newNode("div", ["class", "wiadom_info"]);
    dodajWezly(divWiadomInfo, divPrzeczytana,
            divOdebrana,
            divNadana,
            divAutor);

    // tekst i zdjęcie wiadomości
    var divWiadomTrescZdjecie = newNode("div", ["class", "wiadom_tresc_zdjecie"]);
    if (zdjecie != "") {
        var divWiadomTresc = newNode("div", ["class", "wiadom_tresc wiadom_waska"]);
        var canvZdjecieWiad = newNode("canvas", ["class", "wiadom_zdjecie"]);
        wstawZdjecie(canvZdjecieWiad, zdjecie, false);
        dodajWezly(divWiadomTrescZdjecie, divWiadomTresc, canvZdjecieWiad);
    }
    else {
        var divWiadomTresc = newNode("div", ["class", "wiadom_tresc wiadom_szeroka"]);
        dodajWezly(divWiadomTrescZdjecie, divWiadomTresc);
    }
    divWiadomTresc.innerHTML = w.tresc;

    // wstawienie treści ze zdjęciem  +  czasów z autorem
    var wiad = newNode("div", ["id", "wiad_" + w.id_wiad], ["class", kierunek]);
    dodajWezly(wiad, divWiadomTrescZdjecie, divWiadomInfo);

    // wstawienie gotowej wiadomości do ramki elementu listy wiadomości
    var wiadomosc = newNode("div", ["class", "wiadomosc"]);
    wiadomosc.appendChild(wiad);
    routeData['dane_wiad'][i]["wiadomosc"] = wiad;
    wiad["wiersz_dane_wiad"] = i;
    document.getElementById("wiadom_lista").appendChild(wiadomosc);

    // wstawienie opisów
    wstawOpisyElementu(wiad);
    onMessagesScroll();
    newMapMessage(w, i);
}

//------------------------------------------------------------------------------
//function messageUpdated(oldW, oldI, w, i, modifiedFields) {
function messageUpdated(oldW, oldI, w, i) {
    var wiad = $("#wiad_" + w.id_wiad);
    var n_czas, o_czas, c_czas;
    var czerwona = " alarm";

    // pobranie czasów nadania, odbioru, przeczytania wiadomości
    n_czas = dajTekstDatyPozycji(w.n_poz);
    o_czas = dajTekstDatyPozycji(w.o_poz);
    c_czas = dajTekstDatyPozycji(w.c_poz);
    if (c_czas === "")
        $(".czas_c", wiad).addClass(czerwona);
    else
        $(".czas_c", wiad).removeClass(czerwona);

    if (o_czas === "")
        $(".czas_o", wiad).addClass(czerwona);
    else
        $(".czas_o", wiad).removeClass(czerwona);

    $(".czas_c h4", wiad).html(c_czas);
    $(".czas_o h4", wiad).html(o_czas);
    $(".czas_n h4", wiad).html(n_czas);

    // tekst, autor, zdjęcie wiadomości nie zmieniają się
    messageMapUpdate(oldW, oldI, w, i);
//    messageMapUpdate(oldW, oldI, w, i, modifiedFields);
}

//------------------------------------------------------------------------------
function dajTekstDatyPozycji(locationId) {
    if (locationId == "") {
        return "";
    }
    var location = dajPozycje(locationId);
    if (location == null) {
        return "";
    }
    return dajTekstDaty(location.t);
}


//------------------------------------------------------------------------------
function onMessagesScroll() {
    for (var i = 0; i < routeData['dane_wiad'].length; i++) {
        var message = routeData['dane_wiad'][i];
        if (message.od_kier == 0)
            continue;
        var element = $("#wiad_" + message.id_wiad);
        if (!$(".czas_c", element).hasClass("alarm"))
            continue;
        if (czyWidocznyNaEkranie(element, $("#wiadom_lista"))) {
            markMessageAsRead(message);
            $(".czas_c", element).removeClass("alarm");
        }
    }
}
