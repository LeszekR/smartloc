var timer = null;


//------------------------------------------------------------------------------
function stopTimer() {
    if (timer != null)
        clearInterval(timer);
}

//------------------------------------------------------------------------------
function isShowing(element) {
    return !$('#' + element).hasClass('ukryj');
}

//==============================================================================
function pokazSamochody() {
    stopTimer();

    // show trucks list
    samoch_html.forEach(pokazElement);
    pokazElement('samoch_mapa');
    pokazMapeSamochodow();

    // hide route view
    wiad_html.forEach(ukryjElement);
    ukryjElement('trasa_mapa');
    zdjecie_html.forEach(ukryjElement);

    timer = setInterval(refreshMainList, refreshInterval);
}

//------------------------------------------------------------------------------
function pokazPrzebiegZlecenia(e) {
    stopTimer();

    var orderId = dajNrZlecenia(e);
    refreshRouteView(orderId, false);
    timer = setInterval(refreshRouteView, refreshInterval, orderId, true);

    samoch_html.forEach(ukryjElement);
    ukryjElement('samoch_mapa');
}

//------------------------------------------------------------------------------
function refreshRouteView(orderId, refresh) {

    tworzListeWiadomosci(orderId, refresh);

    if (!refresh) {
        wyslij_wiad.forEach(ukryjElement);
        samoch_html.forEach(ukryjElement);
        ukryjElement('samoch_mapa');

        clearBigPic();
        wiad_html.forEach(pokazElement);
        pokazElement('trasa_mapa');
    }

    if (isShowing('trasa_mapa')) {
        pokazMapeTrasy(orderId);
        pokazGeofencing(orderId, true);
    }
}

//------------------------------------------------------------------------------
function showOrders() {
    refreshOrderList();
    samoch_html.forEach(ukryjElement);
    zlec_html.forEach(pokazElement);
}

//==============================================================================
function pokazZdjecie(powiazanaWiadomosc) {
    wiadZrodlowa = powiazanaWiadomosc;
    zdj = dane_wiad[powiazanaWiadomosc.wiersz_dane_wiad]["plik"];
    zdj = zdj.replace(/-m\./, '\.');
    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");
    wstawZdjecie(canvasElem, zdj, true);

    zdjecie_html.forEach(pokazElement);

    ukryjElement("samoch_mapa");
    ukryjElement("trasa_mapa");
}

//------------------------------------------------------------------------------
function schowajZdjecie() {
    clearBigPic();
    zdjecie_html.forEach(ukryjElement);
    pokazElement("trasa_mapa");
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
    ukryjElement("samoch_mapa")
}

//------------------------------------------------------------------------------
function ukryjWiadomosc() {
    pokazElement("samoch_mapa")
    wyslij_wiad.forEach(ukryjElement);
}

//==============================================================================
function pokazWiadAdresyN() {
    policzZaznaczone();
    if (nZaznaczonych < 2) {
        pokazElement("wiad_adresy");
        ukryjElement("wiad_liczba_odb")
    }
    else {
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
