var timer = null;

// mainList
// route
// orders
// picture
// newMessage
var activeView = "mainList";

//------------------------------------------------------------------------------
function stopTimer() {
    if (timer != null)
        clearInterval(timer);
}

//------------------------------------------------------------------------------
function setActiveView(viewName) {
    stopTimer();

    switch (viewName) {
        case "mainList":
            timer = setInterval(refreshMainList, refreshInterval);
            refreshMap(mapaSamochodow);
            break;

        case "route":
            timer = setInterval(refreshRouteView, refreshInterval, currentOrderId, true);
            refreshMap(routeMap);
            break;

        case "orders":
        case "picture":
        case "newMessage":
            break;

        default:
            console.log("Invalid view name: " + viewName);
            return;
    }
    activeView = viewName;
}

//==============================================================================
function pokazSamochody() {
    if (activeView == "orders") {
        zlec_html.forEach(ukryjElement);
    }

    ukryjAutaWZasiegu();

    samoch_html.forEach(pokazElement);
    pokazElement("samoch_mapa");
    pokazMapeSamochodow();

    wiad_html.forEach(ukryjElement);
    zdjecie_html.forEach(ukryjElement);

    zlec_html.forEach(ukryjElement);

    setActiveView("mainList");
}

//------------------------------------------------------------------------------
function showRoute() {
    wyslij_wiad.forEach(ukryjElement);
    samoch_html.forEach(ukryjElement);
    ukryjElement("samoch_mapa");

    clearBigPic();
    wiad_html.forEach(pokazElement);


    setActiveView("route");
}

//------------------------------------------------------------------------------
function showOrders() {
    initOrderList();
    samoch_html.forEach(ukryjElement);
    zlec_html.forEach(pokazElement);
    pokazElement("samoch_mapa");

    setActiveView("orders");
}

//==============================================================================
function pokazZdjecie(powiazanaWiadomosc) {
    wiadZrodlowa = powiazanaWiadomosc;
    zdj = dane_wiad[powiazanaWiadomosc.wiersz_dane_wiad]["plik"];
    zdj = zdj.replace(/-m\./, '\.');
    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");
    wstawZdjecie(canvasElem, zdj, true);

    zdjecie_html.forEach(pokazElement);

    wyslij_wiad.forEach(ukryjElement);
    ukryjElement("samoch_mapa");
    ukryjElement("trasa_mapa");

    setActiveView("picture");
}

//------------------------------------------------------------------------------
function schowajZdjecie() {
    clearBigPic();
    zdjecie_html.forEach(ukryjElement);
    wyslij_wiad.forEach(ukryjElement);
    pokazElement("trasa_mapa");

    setActiveView("route");
}

//==============================================================================
function pokazAkcjeSamochodu(e) {
    var evn = e || window.event;
    evn.preventDefault();
    tworzAkcjeSamochodu(e.target.parentNode);
    pokazElement("szyba_akcje_samochodu");
}

//------------------------------------------------------------------------------
function ukryjAkcjeSamochodu() {
    ukryjElement("szyba_akcje_samochodu");
}

//==============================================================================
function pokazFiltrSamochodow() {
    tworzFiltrSamochodow();
    pokazElement("szyba_filtr_samochodow");
}

//------------------------------------------------------------------------------
function ukryjFiltrSamochodow() {
    ukryjElement("szyba_filtr_samochodow");
}

//==============================================================================
function pokazMenu() {
    var przycisk = dajElemPoId("prz_ustawienia");
    var menu = dajElemPoId("okno_menu");
    var przycRect = przycisk.getBoundingClientRect();
    var szerPrzy = przycRect.right - przycRect.left;
    menu.style.left = (przycisk.offsetLeft + szerPrzy - 190).toString() + "px";
    menu.style.top = "-0.2rem";
    pokazElement("szyba_menu");
}

//------------------------------------------------------------------------------
function ukryjMenu() {
    ukryjElement("szyba_menu");
}

//==============================================================================
function pokazKolory() {
    ukryjMenu();
    pokazElement("szyba_kolory");
}

//------------------------------------------------------------------------------
function ukryjKolory() {
    ukryjElement("szyba_kolory");
}

//==============================================================================
function pokazWiadomosc() {
    ustawAdresyWiadomosc()
    wyslij_wiad.forEach(pokazElement);
    zdjecie_html.forEach(ukryjElement);
    ukryjElement("samoch_mapa");
    ukryjElement("trasa_mapa");

    setActiveView("newMessage");
}

//------------------------------------------------------------------------------
function ukryjWiadomosc() {
    pokazElement("samoch_mapa")
    wyslij_wiad.forEach(ukryjElement);

    setActiveView("mainList");
}

//==============================================================================
function pokazWiadAdresyN() {
    policzZaznaczone();
    if (nZaznaczonych < 2) {
        pokazElement("wiad_adresy");
        ukryjElement("wiad_liczba_odb")
    } else {
        $("#n_samoch_wybranych").html(nZaznaczonych);
        pokazElement("wiad_liczba_odb")
        ukryjElement("wiad_adresy");
    }
}

//==============================================================================
function pokazDialog() {
    pokazElement("szyba_dialog");
}

//------------------------------------------------------------------------------
function ukryjDialog() {
    ukryjElement("szyba_dialog");
}

//==============================================================================
function pokazDodajUzytkownika() {
    ukryjMenu();
    initDodajUzytk();
    pokazElement("szyba_dodaj_uzytk");
    $('#grupa').focus();
}

//------------------------------------------------------------------------------
function ukryjDodajUzytkownika() {
    ukryjElement("szyba_dodaj_uzytk");
    if ($('#form_zapomnialem').css("display") != "none")
        ukryjZapomnialem();
}

//==============================================================================
function pokazWyborPlikow() {
    var wyborPlikow = $('#wybor_plikow');
    $(wyborPlikow).val('');
    $(wyborPlikow).trigger('click');
}
