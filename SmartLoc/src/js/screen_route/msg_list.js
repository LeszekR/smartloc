var routeData = {
    pozycje: [],
    wiadomosci: [],
    adresy: []
}
var dan_adr_pelne = [];
var dane_zlec_wysl = '';


//==============================================================================
function refreshRouteView() {

    var oldRouteData = routeData;
    dajTrase();

    if (routeData === '') {
        dialog('W bazie danych nie ma żadnych wiadomości ani pozycji do zlecenia ' + currentOrderId + '.');
        document.getElementById("wiadom_lista").innerHTML = "";
        return;
    }

    // make sure the map has ben initiated
    makeRouteMap();

    // nothing's changed
    if (oldRouteData === routeData)
        return;

    // replace route with another one
    if (currentOrderId !== oldOrderId) {
//        drawRouteMap();
        tworzListeWiadomosci();
//        pokazGeofencing(true);
        oldOrderId = currentOrderId;
//        return;
    }

    // introduce changes to current route
//    var posChange, msgChange, adrChange;
//
//    if (oldRouteData['pozycje'].length !== routeData['pozycje'].length) {
//        posChange = true;
//        mergeArrays(
    let posChange, msgChange, adrChange;

    // TODO - TU PRZERWAŁEM - POSITION ARRAYS MUST BE DEEP-COMPARED - SAME NUMBER IS NOT ENOUGH FOR DIFF ROUTES
    posChange = oldRouteData['pozycje'].length !== routeData['pozycje'].length;

    if (posChange)
        msgChange = mergeArrays(
                oldRouteData['wiadomosci'], routeData['wiadomosci'],
                'id',
                newMessage, null, messageUpdated,
                true);

    let adrChange = mergeArrays(
            oldRouteData['adresy'], routeData['adresy'],
            'id',
            newRouteAddrMarker, null, routeAddressUpdate,
            false);

    if (posChange || msgChange || adrChange) {
        drawRouteMap();
        pokazGeofencing(true);
        addActionsMsgList();
    }

    // dev mode
    if (isDevMode())
        addJscToMsgs(routeData);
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

//------------------------------------------------------------------------------
function tworzListeWiadomosci() {

    var dane_wiad = routeData['wiadomosci'];
    var dane_adr = routeData['adresy'];

    // usunięcie poprzednich wiadoości
    document.getElementById("wiadom_lista").innerHTML = "";

    // pobranie zlecenia wybranego z listy przez użytkownika
    var zlec;
    for (var i = 0; i < truckData.length; i++) {
        zlec = truckData[i];
        if (zlec["nr_zlec_naszego"] === currentOrderId)
            break;
    }

    // pobranie miejsc i terminów załadunku i rozładunku
    var zalad = "";
    var rozlad = "";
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
    var zalad_termin = zlec["zalad_termin"];
    var rozlad_termin = zlec["rozlad_termin"];

    // wstawienie danych zlecenia do nagłówków wiadomości
    htmlWiadomosci(zlec, currentOrderId, zalad_termin, rozlad_termin, zalad, rozlad);

//    // utworzenie elementów DOM dla wszystkich wiadomości
//    for (var i = 0; i < dane_wiad.length; i++)
//        newMessage(dane_wiad[i], i);

    // wstawienie opisów
    wstawOpisyElementu('wiadom_lista');

//    // actions
//    addActions("listaWiadomosci");
//    $("#wiadom_lista").on("scroll", onMessagesScroll);
//    onMessagesScroll();

//    // dev mode
//    if (isDevMode())
//        addJscToMsgs(routeData);
}
//------------------------------------------------------------------------------
function addActionsMsgList() {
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
    dodajWezly(divWiadomInfo, divPrzeczytana, divOdebrana, divNadana, divAutor);

    // tekst i zdjęcie wiadomości
    var divWiadomTrescZdjecie = newNode("div", ["class", "wiadom_tresc_zdjecie"]);
    if (zdjecie === "") {
        var divWiadomTresc = newNode("div", ["class", "wiadom_tresc wiadom_szeroka"]);
        dodajWezly(divWiadomTrescZdjecie, divWiadomTresc);
    }
    else {
        var divWiadomTresc = newNode("div", ["class", "wiadom_tresc wiadom_waska"]);
        var canvZdjecieWiad = newNode("canvas", ["class", "wiadom_zdjecie"]);
        wstawZdjecie(canvZdjecieWiad, zdjecie, false);
        dodajWezly(divWiadomTrescZdjecie, divWiadomTresc, canvZdjecieWiad);
    }
    divWiadomTresc.innerHTML = w.tresc;

    // wstawienie treści ze zdjęciem  +  czasów z autorem
    var wiad = newNode("div", ["id", "wiad_" + w.id_wiad], ["class", kierunek]);
    dodajWezly(wiad, divWiadomTrescZdjecie, divWiadomInfo);

    // wstawienie gotowej wiadomości do ramki elementu listy wiadomości
    var wiadomosc = newNode("div", ["class", "wiadomosc"]);
    wiadomosc.appendChild(wiad);
    routeData['wiadomosci'][i]["wiadomosc"] = wiad;
    wiad["wiersz_dane_wiad"] = i;
    document.getElementById("wiadom_lista").appendChild(wiadomosc);

    // wstawienie opisów
    wstawOpisyElementu(wiad);
    onMessagesScroll();
    newMapMessage(w, wiad);
}

//------------------------------------------------------------------------------
// parameter 'oldData' has to be present as 1 param. - required by signature of onElementModify()
//function messageUpdated(oldW, oldI, w) {
function messageUpdated(oldData, newData) {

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
    var message, element;
    for (var i = 0; i < routeData['wiadomosci'].length; i++) {
        message = routeData['wiadomosci'][i];

        if (message.od_kier === 0)
            continue;

        element = $("#wiad_" + message.id_wiad);

        if (!$(".czas_c", element).hasClass("alarm"))
            continue;

        if (czyWidocznyNaEkranie(element, $("#wiadom_lista"))) {
            markMessageAsRead(message);
            $(".czas_c", element).removeClass("alarm");
        }
    }
}
