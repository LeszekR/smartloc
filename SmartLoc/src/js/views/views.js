
// DIALOG - KOMUNIKAT DLA UŻYTKOWNIKA
//==============================================================================
function pokazDialog() {
    pokazElement("szyba,okno_dialog");
}
//------------------------------------------------------------------------------
function ukryjDialog() {
    ukryjElement("szyba,okno_dialog");
}

//==============================================================================
function pokazProgres() {
    pokazElement("szyba,okno_progres");
}
//------------------------------------------------------------------------------
function ukryjProgres() {
    ukryjElement("szyba,okno_progres");
}


// EKRAN: TRUCKS
//==============================================================================
function showTrucks() {
    switch (frozenView) {
        case 'currentOrders':
            showOrdCurrent();
            break;
        case 'closedOrders':
            showOrdClosed();
            break;
        default:
            showOrdCurrent();
    }
}

//------------------------------------------------------------------------------
function showOrdCurrent() {
//    clearCarsWithinRangeView();

    samoch_html.forEach(pokazElement);
    wiad_html.forEach(ukryjElement);
    zdjecie_html.forEach(ukryjElement);
    zlec_html.forEach(ukryjElement);
    pokazElement("samoch_mapa");

    activateView("currentOrders");
    makeTruckList();
    ukryjMenuZlecZamkn();
}

//------------------------------------------------------------------------------
function showRoute() {
    frozenView = actiView;

    setTimeout(function () {

        wyslij_wiad.forEach(ukryjElement);
        samoch_html.forEach(ukryjElement);
        ukryjElement("samoch_mapa");
        clearBigPic();

        wiad_html.forEach(pokazElement);
        activateView("route");
    }, 1);
}

//------------------------------------------------------------------------------
function showOrdClosed() {
    ukryjOknoZlecZamkn(false);
    pokazProgres();

    setTimeout(function () {
        samoch_html.forEach(pokazElement);

        ukryjElement("samoch_mapa");
        wiad_html.forEach(ukryjElement);
        zdjecie_html.forEach(ukryjElement);
        zlec_html.forEach(ukryjElement);

        activateView("closedOrders");
        ukryjProgres();
    }, 1);
}

//------------------------------------------------------------------------------
function showOrdUnassig() {
    frozenView = actiView;

    ukryjMenuZlecZamkn();
    pokazProgres();

    setTimeout(function () {
        makeOrderList();

        samoch_html.forEach(ukryjElement);
        zlec_html.forEach(pokazElement);
        pokazElement("samoch_mapa");

        activateView("unassignedOrders");
        ukryjProgres();
    }, 1);
}


// OKNO WYBORU ZLECEŃ ZAMKNIĘTYCH
//==============================================================================
function pokazOknoZlecZamkn() {
    stopTimer();
    frozenView = actiView;
    ukryjMenuZlecZamkn();
    pokazProgres();
    setTimeout(function () {
        initOrdersClosed();
        ukryjProgres();
        pokazElement("szyba,okno_zlec_zamkn", false);
        $('#okres_zlec_zamkn_od').focus();
    }, 1);
}
//------------------------------------------------------------------------------
function ukryjOknoZlecZamkn(cancel) {
    if (cancel === true)
        activateView(frozenView);
    ukryjElement("szyba,okno_zlec_zamkn");
}


// ZDJĘCIE
//==============================================================================
function pokazZdjecie(powiazanaWiadomosc) {
    stopTimer();
    wiadZrodlowa = powiazanaWiadomosc;
    zdj = routeData['wiadomosci'][powiazanaWiadomosc.wiersz_routeData['wiadomosci']]["plik"];
    zdj = zdj.replace(/-m\./, '\.');
    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");
    wstawZdjecie(canvasElem, zdj, true);

    zdjecie_html.forEach(pokazElement);

    wyslij_wiad.forEach(ukryjElement);
    ukryjElement("samoch_mapa");
    ukryjElement("trasa_mapa");

}

//------------------------------------------------------------------------------
function ukryjZdjecie() {
    clearBigPic();
    zdjecie_html.forEach(ukryjElement);
    wyslij_wiad.forEach(ukryjElement);
    pokazElement("trasa_mapa");

    activateView("route");
}


// OKNO AKCJE SAMOCHODU
//==============================================================================
function pokazAkcjeSamochodu(e) {
    var evn = e || window.event;
    evn.preventDefault();
    var wrsz = dajWiersz(e);
    wybierzWiersz(wrsz);
    pokazAkcjeSamochoduWr(wrsz);
}

//------------------------------------------------------------------------------
function pokazAkcjeSamochoduWr(wrsz) {
    wybierzWiersz(wrsz);
    tworzAkcjeSamochodu();
    pokazElement("szyba,okno_akcje_samochodu");
}

//------------------------------------------------------------------------------
function showTruckActionsButton() {
    if (nZaznaczonychAut !== 0)
        dialog(slownik['wybierz_1_auto']);
    else {
        tworzAkcjeSamochodu();
        pokazElement("szyba,okno_akcje_samochodu");
    }
}

//------------------------------------------------------------------------------
function ukryjAkcjeSamochodu() {
    ukryjElement("szyba,okno_akcje_samochodu");
}


// OKNO ZMIANY STATUSU ADRESU ZLECENIA
//==============================================================================
function showAddrStatusWindow(marker) {

    // To make reading width and height of 'okno_adres_zlec' possible
    // its parent element must be displayed - it must not have 'display: none'.
    // But it may have 'visibility: hidden'.
    // Since functions pokazElement / ukryjElement set class with 'display: none'
    // it was necessary to add notVisible class, call pokazElement(..) and remove notVisible class here.
    //
    var szyba = dajElemPoId('szyba');
    szyba.classList.add('notVisible');
    pokazElement("szyba,okno_adres_zlec", false);
    tworzAdresStatus(marker);
    szyba.classList.remove('notVisible');
}

//------------------------------------------------------------------------------
function hideAddrStatusWindow(e) {
    ukryjElement("szyba,okno_adres_zlec");
}


// FILTR
//==============================================================================
function pokazFiltrSamochodow(e) {
    tworzFiltrSamochodow(e);
    pokazElement("szyba,okno_filtr_samochodow", false);
}
function ukryjFiltrSamochodow() {
    ukryjElement("szyba,okno_filtr_samochodow");
}


// MENU
//==============================================================================
function pokazMenu(e) {
    var przycisk = dajElemPoId("prz_ustawienia");
    var menu = dajElemPoId("okno_menu");
    var przycRect = przycisk.getBoundingClientRect();
    var szerPrzy = przycRect.right - przycRect.left;
    menu.style.left = (przycisk.offsetLeft + szerPrzy - 190).toString() + "px";
    menu.style.top = "-0.2rem";
    pokazElement("szyba,okno_menu", false);
}
//------------------------------------------------------------------------------
function ukryjMenu() {
    ukryjElement("szyba,okno_menu");
}


// MENU RODZAJU ZLECEŃ KTÓRE MAJĄ BYĆ POKAZANE W PRAWEJ CZĘŚCI EKRANU
//==============================================================================
function pokazMenuZlecZamkn() {
    var przycisk = dajElemPoId("prz_sam_zlecenia");
    var menu = dajElemPoId("okno_menu_zlec_zamkn");

    pokazElement("szyba,okno_menu_zlec_zamkn", false);

    var przycRect = przycisk.getBoundingClientRect();
    var menuRect = menu.getBoundingClientRect();
    var wysMenu = menuRect.bottom - menuRect.top;

    menu.style.left = (przycRect.left).toString() + "px";
    menu.style.top = (przycRect.top - wysMenu - 32).toString() + "px";
}
//------------------------------------------------------------------------------
function ukryjMenuZlecZamkn() {
    ukryjElement("szyba,okno_menu_zlec_zamkn");
}


// OKNO KOLORY
//==============================================================================
function pokazKolory() {
    getColorThemes();
    ukryjMenu();
    pokazElement("szyba,okno_kolory");
}
//------------------------------------------------------------------------------
function ukryjKolory() {
    ukryjElement("szyba,okno_kolory");
}


// EKRAN TWORZENIA WIADOMOŚCI
//==============================================================================
function pokazWiadomosc() {
    stopTimer();
    ustawAdresyWiadomosc()
    wyslij_wiad.forEach(pokazElement);
    zdjecie_html.forEach(ukryjElement);
    ukryjElement("samoch_mapa");
    ukryjElement("trasa_mapa");
}
//------------------------------------------------------------------------------
function ukryjWiadomosc() {
    pokazElement("samoch_mapa")
    wyslij_wiad.forEach(ukryjElement);
    activateView("currentOrders");
}


//==============================================================================
function pokazWiadAdresyN() {
    policzZaznaczone();
    if (nZaznaczonychAut < 2) {
        pokazElement("wiad_adresy");
        ukryjElement("wiad_liczba_odb")
    }
    else {
        $("#n_samoch_wybranych").html(nZaznaczonychAut);
        pokazElement("wiad_liczba_odb")
        ukryjElement("wiad_adresy");
    }
}


// OKNO DODAWANIA UŻYTKOWNIKA
//==============================================================================
function pokazDodajUzytkownika() {
    stopTimer();
    frozenView = actiView;
    ukryjMenu();
    pokazProgres();
    setTimeout(function () {
        initDodajUzytk();
        pokazElement("szyba,okno_dodaj_uzytk");
        $('#grupa').focus();
        ukryjProgres();
    }, 1);
}

//------------------------------------------------------------------------------
function ukryjDodajUzytkownika(tx) {
    activateView(frozenView);
    ukryjElement("szyba,okno_dodaj_uzytk");
    if ($('#form_zapomnialem').css("display") != "none")
        ukryjZapomnialem();
    dialog(tx);
}


// OKNO ZMIANY HASŁA
//==============================================================================
function pokazZmienHaslo() {
    ukryjMenu();
    initZmienHaslo();
    pokazElement("szyba,okno_dodaj_uzytk");
    $('#haslo').focus();
}
//------------------------------------------------------------------------------
function ukryjZmienHaslo() {
    ukryjElement("szyba,okno_dodaj_uzytk");
    if ($('#form_zapomnialem').css("display") != "none")
        ukryjZapomnialem();
}


// FILE CHOOSER - WYBÓR ZDJĘCIA DO WYSŁANIA
//==============================================================================
function pokazWyborPlikow() {
    var wyborPlikow = $('#wybor_plikow');
    $(wyborPlikow).val('');
    $(wyborPlikow).trigger('click');
}

