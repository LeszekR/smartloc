"use strict"


var routeData = {
    pozycje: [],
    wiadomosci: [],
    adresy: []
}
var dan_adr_pelne = [];
var dane_zlec_wysl = '';


//==============================================================================
function refreshRouteView() {
    // make sure the map has ben initiated
    makeRouteMap();

    // get new data from server
    var oldRouteData = routeData;
    dajTrase();
    if (routeData === '') {
        dialog('W bazie danych nie ma żadnych wiadomości ani pozycji do zlecenia ' + currentOrderId + '.');
        clearOldMsgs();
        return;
    }
    
    // nothing's changed
    // ......................................................
    if (oldRouteData === routeData)
        return;

    // replace route with another one
    // ......................................................
    let ordChange = oldOrderId !== currentOrderId;
    if (ordChange) {
        oldOrderId = currentOrderId;
        routeMapMarkerManager.deleteAll();
        refillMsgListHeaders(truckDataArr, routeData, currentOrderId);
        clearOldMsgs();
    }

    // create or update route msgs and markers
    // ......................................................
    let posChange = isPosChange(oldRouteData, routeData);
    let adrChange = updAddresses(oldRouteData, routeData, newRouteAddrMarker, routeAddressUpdate);
    let msgChange;
    if (ordChange || posChange)
        msgChange = updMsgList(oldRouteData, routeData, newMessage, messageUpdate);


    // update route map: covered route, remaining route, centering of the map
    // ......................................................
    if (ordChange || posChange || adrChange || msgChange) {
        if (msgChange)
            addActionsMsgList();
        routeMapMarkerManager.centerAllMarkers();
        drawRouteMap();
        pokazGeofencing(true);
        if (isDevMode())
            addJscToMsgs(routeData);
    }
}
//------------------------------------------------------------------------------
function isPosChange(oldRouteData, routeData) {
    return oldRouteData['pozycje'].length !== routeData['pozycje'].length;
}
//------------------------------------------------------------------------------
function updAddresses(oldRouteData, routeData, newRouteAddrMarker, routeAddressUpdate) {
    return mergeArrays(
            oldRouteData['adresy'], routeData['adresy'],
            'id',
            newRouteAddrMarker, null, routeAddressUpdate,
            false);
}
//------------------------------------------------------------------------------
function updMsgList(oldRouteData, routeData, newMessage, messageUpdate) {
    return mergeArrays(
            oldRouteData['wiadomosci'], routeData['wiadomosci'],
            'id',
            newMessage, null, messageUpdate,
            true);
}


// CALLBACKS
//==============================================================================
function messageUpdate(oldData, newData) {
    $(newData.wiersz).data = $(oldData.wiersz).data;

    var msgNode = $("#wiad_" + newData.id_wiad);
    var n_czas, o_czas, c_czas;
    var czerwona = " alarm";

    // pobranie czasów nadania, odbioru, przeczytania wiadomości
    n_czas = dajTekstDatyPozycji(newData.n_poz);
    o_czas = dajTekstDatyPozycji(newData.o_poz);
    c_czas = dajTekstDatyPozycji(newData.c_poz);
    if (c_czas === "")
        $(".czas_c", msgNode).addClass(czerwona);
    else
        $(".czas_c", msgNode).removeClass(czerwona);

    if (o_czas === "")
        $(".czas_o", msgNode).addClass(czerwona);
    else
        $(".czas_o", msgNode).removeClass(czerwona);

    $(".czas_c h4", msgNode).html(c_czas);
    $(".czas_o h4", msgNode).html(o_czas);
    $(".czas_n h4", msgNode).html(n_czas);

    // tekst, autor, zdjęcie wiadomości nie zmieniają się
    var msgParentNode = msgNode.parent(".wiadomosc");
    messageMapUpdate(newData, msgParentNode);
}
//------------------------------------------------------------------------------
function onMessagesScroll() {
    var msgData, msgNode;
    for (var i = 0; i < routeData['wiadomosci'].length; i++) {
        msgData = routeData['wiadomosci'][i];
        if (msgData.od_kier === 0)
            continue;
        msgNode = $("#wiad_" + msgData.id_wiad);
        if (!$(".czas_c", msgNode).hasClass("alarm"))
            continue;
        onMsgScrollVisible(msgData, msgNode);
    }
}
//------------------------------------------------------------------------------
function onMsgScrollVisible(msgData, msgNode) {
    if (czyWidocznyNaEkranie(msgNode, $("#wiadom_lista"))) {
        dbMarkMessageAsRead(msgData);
        $(".czas_c", msgNode).removeClass("alarm");
    }
}


// MSG LIST WINDOW CONSTRUCTION
//==============================================================================
function clearOldMsgs() {
    document.getElementById("wiadom_lista").innerHTML = "";
}
//------------------------------------------------------------------------------
function refillMsgListHeaders(truckDataArr, routeData, currentOrderId) {
    let dane_adr = routeData['adresy'];
    let truckData = getClickedOrder(truckDataArr, currentOrderId);
    fillRouteWindowHeaders(dane_adr, truckData, currentOrderId);
}
//------------------------------------------------------------------------------
function fillRouteWindowHeaders(dane_adr, truckData, currentOrderId) {
    let zalad = "", rozlad = "";
    if (dane_adr !== "") {
        dane_adr.forEach(function (miejsce) {
            if (miejsce["zal_rozl"] === "zal")
                zalad = zalad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
            else
                rozlad = rozlad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
        });
    }
    zalad.slice(1, zalad.length - 4);
    rozlad.slice(1, rozlad.length - 4);

    var zalad_termin = truckData["zalad_termin"];
    var rozlad_termin = truckData["rozlad_termin"];

    // wstawienie danych zlecenia do nagłówków wiadomości
    htmlWiadomosci(truckData, currentOrderId, zalad_termin, rozlad_termin, zalad, rozlad);
}


// MSG DIVS CONSTRUCTION
//==============================================================================
function newMessage(msgData, i) {
    let msgNode = createMsgNode(msgData);
    wstawOpisyElementu(msgNode);
    putMsgNodeOnScreen(msgNode);
    linkMsgNodeWithRouteData(msgNode, routeData, i);
    onMsgScrollVisible(msgData, msgNode);
    newMapMessage(msgData, msgNode);
}
//------------------------------------------------------------------------------
function putMsgNodeOnScreen(msgNode) {
    var msgWrap = newNode("div", ["class", "wiadomosc"]);
    msgWrap.appendChild(msgNode);
    document.getElementById("wiadom_lista").appendChild(msgWrap);
}
//------------------------------------------------------------------------------
function linkMsgNodeWithRouteData(msgNode, routeData, i) {
    routeData['wiadomosci'][i]["wiadomosc"] = msgNode;
    msgNode["wiersz_dane_wiad"] = i;
}
//------------------------------------------------------------------------------
function addActionsMsgList() {
    addActions("listaWiadomosci");
    $("#wiadom_lista").on("scroll", onMessagesScroll);
}
//------------------------------------------------------------------------------
function createMsgNode(msgData) {
    var kierunek, autor, zdjecie;
    var n_czas, o_czas, c_czas;
    var o_tlo, c_tlo;
    var czerwona = " alarm";

    // wiadomość do/od kierowcy, autor wiadomości
    kierunek = msgData.od_kier == 0 ? "wiadom_wych" : "wiadom_przych";
    autor = msgData.nadaw;
    zdjecie = msgData.plik;

    // pobranie czasów nadania, odbioru, przeczytania wiadomości
    n_czas = dajTekstDatyPozycji(msgData.n_poz);
    o_czas = dajTekstDatyPozycji(msgData.o_poz);
    c_czas = dajTekstDatyPozycji(msgData.c_poz);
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
    dodajWezly(divWiadomInfo, divPrzeczytana, divOdebrana, divNadana, divAutor);

    // tekst i zdjęcie wiadomości
    var divWiadomTrescZdjecie = newNode("div", ["class", "wiadom_tresc_zdjecie"]);
    var divWiadomTresc, canvZdjecieWiad;
    if (zdjecie === "") {
        divWiadomTresc = newNode("div", ["class", "wiadom_tresc wiadom_szeroka"]);
        dodajWezly(divWiadomTrescZdjecie, divWiadomTresc);
    }
    else {
        divWiadomTresc = newNode("div", ["class", "wiadom_tresc wiadom_waska"]);
        canvZdjecieWiad = newNode("canvas", ["class", "wiadom_zdjecie"]);
        wstawZdjecie(canvZdjecieWiad, zdjecie, false);
        dodajWezly(divWiadomTrescZdjecie, divWiadomTresc, canvZdjecieWiad);
    }
    divWiadomTresc.innerHTML = msgData.tresc;

    // wstawienie treści ze zdjęciem  +  czasów z autorem
    var wiad = newNode("div", ["id", "wiad_" + msgData.id_wiad], ["class", kierunek]);
    dodajWezly(wiad, divWiadomTrescZdjecie, divWiadomInfo);

    return wiad;
}


// GETTERS
//==============================================================================
function getClickedOrder(truckDataArr, currentOrderId) {
    let truckData;
    for (var i = 0; i < truckDataArr.length; i++) {
        truckData = truckDataArr[i];
        if (truckData["nr_zlec_naszego"] === currentOrderId)
            return truckData;
    }
    throw 'ERROR: msg_list.js / getMarkedOrder() - marked order has not been found';
}
//------------------------------------------------------------------------------
function dajTekstDatyPozycji(locationId) {
    if (locationId == "")
        return "";
    var location = dajPozycje(locationId);
    if (location == null)
        return "";
    return dajTekstDaty(location.t);
}
//------------------------------------------------------------------------------
function dajPozycje(nr_pozycji) {
    var pozycja;
    for (var i in routeData['pozycje']) {
        pozycja = routeData['pozycje'][i];
        if (pozycja.id === nr_pozycji)
            return pozycja;
    }
    return null;
}
