var refreshOrderViewTimer = null;


//==============================================================================
function showMainScreen(show) {
    if (show) {
        $('#lewa').removeClass('lewa');
        $('#prawa').removeClass('prawa');
        $('#lewa').addClass('lewa_glowna');
        $('#prawa').addClass('prawa_glowna');
    }
    else {
        $('#lewa').removeClass('lewa_glowna');
        $('#prawa').removeClass('prawa_glowna');
        $('#lewa').addClass('lewa');
        $('#prawa').addClass('prawa');
    }
}

//------------------------------------------------------------------------------
function pokazSamochody() {
    showMainScreen(true);
    samoch_html.forEach(pokazElement);
    pokazMapeSamochodow();
    pokazGeofencing(nrZlecTrasy, false);
    wiad_html.forEach(ukryjElement);
    zdjecie_html.forEach(ukryjElement);
}

//------------------------------------------------------------------------------
function pokazPrzebiegZlecenia(e) {
    var nrZlecenia = dajNrZlecenia(e);
    showMainScreen(false);
    refreshRouteView(nrZlecenia);
    if (refreshOrderViewTimer != null) {
        clearInterval(refreshOrderViewTimer);
    }
    //refreshOrderViewTimer = setInterval(refreshOrderView, dataRefreshInterval, orderId);
}

//------------------------------------------------------------------------------
function refreshRouteView(orderId) {
    if (!$('#lewa').hasClass('lewa')) { // order not currently visible
        return;
    }

    var positionsCount = dane_poz.length
    var messagesCount = dane_wiad.length

    // pobranie danych zlecenia
    dajPozycjeAll(orderId);
    dajAdresy(orderId);
    dajWiadomosci(orderId);

    if (positionsCount == dane_poz.length && messagesCount == dane_wiad.length) {
        return; // No new data
    }

    tworzListeWiadomosci(orderId);
    addActions("listaWiadomosci");

    var canvas = dajElemPoId("wiadomosc_zdjecie_duze");
    canvas.getContext('2d').clearRect(0, 0, canvas.width, canvas.height);

    wyslij_wiad.forEach(ukryjElement);
    samoch_html.forEach(ukryjElement);
    wiad_html.forEach(pokazElement);
    pokazMapeTrasy(orderId);

    pokazGeofencing(orderId, true);
}

//------------------------------------------------------------------------------
function showOrders() {
    refreshOrderList();
    showMainScreen(true);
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

    ukryjElement("samoch_mapa");
    ukryjElement("trasa_mapa");
    zdjecie_html.forEach(pokazElement);
}

//------------------------------------------------------------------------------
function schowajZdjecie() {
    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");
    canvasElem.getContext('2d').clearRect(0, 0, canvasElem.width, canvasElem.height);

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

