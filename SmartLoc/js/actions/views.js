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
    dialog("Wczytuję...", true, false);
}
//------------------------------------------------------------------------------
function ukryjProgres() {
    ukryjDialog();
}

//==============================================================================
function pokazSamochody() {
    samoch_html.forEach(pokazElement);    
    wiad_html.forEach(ukryjElement);
    zdjecie_html.forEach(ukryjElement);
    zlec_html.forEach(ukryjElement);
    pokazElement("samoch_mapa");
}

//------------------------------------------------------------------------------
function showTrucks() {    
    clearCarsWithinRangeView();
    pokazSamochody();
    activateTimer("currentOrders");
    ukryjMenuZlecZamkn();
//    ukryjDialog();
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

        activateTimer("closedOrders");
        ukryjDialog();
    }, 1);
}

//------------------------------------------------------------------------------
function showRoute() {
    wyslij_wiad.forEach(ukryjElement);
    samoch_html.forEach(ukryjElement);
    ukryjElement("samoch_mapa");
    clearBigPic();

    wiad_html.forEach(pokazElement);
    activateTimer("route");
}

//------------------------------------------------------------------------------
function showOrders() {
    ukryjMenuZlecZamkn();
    pokazProgres();

    setTimeout(function () {
        initOrderList();
        samoch_html.forEach(ukryjElement);
        zlec_html.forEach(pokazElement);
        pokazElement("samoch_mapa");

        activateTimer("unassignedOrders");
        ukryjDialog();
    }, 1);
}

//==============================================================================
function pokazOknoZlecZamkn() {
    stopTimer();
    frozenView = activeView;
    ukryjMenuZlecZamkn();
    pokazProgres();
    setTimeout(function () {
        initOrdersClosed();
        ukryjProgres();
        pokazElement("szyba,okno_zlec_zamkn");
        $('#okres_zlec_zamkn_od').focus();
    }, 1);
}
//------------------------------------------------------------------------------
function ukryjOknoZlecZamkn(cancel) {
    if (cancel === true)
        activateTimer(frozenView);
    ukryjElement("szyba,okno_zlec_zamkn");
}

//==============================================================================
function pokazZdjecie(powiazanaWiadomosc) {
    stopTimer();
    wiadZrodlowa = powiazanaWiadomosc;
    zdj = routeData['dane_wiad'][powiazanaWiadomosc.wiersz_routeData['dane_wiad']]["plik"];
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

    activateTimer("route");
}

//==============================================================================
function pokazAkcjeSamochodu(e) {
    var evn = e || window.event;
    evn.preventDefault();
    wybierzWiersz(e);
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

//==============================================================================
function pokazFiltrSamochodow() {
    tworzFiltrSamochodow();
    pokazElement("szyba,okno_filtr_samochodow");
}
function ukryjFiltrSamochodow() {
    ukryjElement("szyba,okno_filtr_samochodow");
}

//==============================================================================
function pokazMenu() {
    var przycisk = dajElemPoId("prz_ustawienia");
    var menu = dajElemPoId("okno_menu");
    var przycRect = przycisk.getBoundingClientRect();
    var szerPrzy = przycRect.right - przycRect.left;
    menu.style.left = (przycisk.offsetLeft + szerPrzy - 190).toString() + "px";
    menu.style.top = "-0.2rem";
    pokazElement("szyba,okno_menu");
}
//------------------------------------------------------------------------------
function ukryjMenu() {
    ukryjElement("szyba,okno_menu");
}

//==============================================================================
function pokazMenuZlecZamkn() {
    var przycisk = dajElemPoId("prz_sam_zlecenia");
    var menu = dajElemPoId("okno_menu_zlec_zamkn");

    pokazElement("szyba,okno_menu_zlec_zamkn");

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


//==============================================================================
function pokazKolory() {
    ukryjMenu();
    pokazElement("szyba,okno_kolory");
}
//------------------------------------------------------------------------------
function ukryjKolory() {
    ukryjElement("szyba,okno_kolory");
}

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
    activateTimer("currentOrders");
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

//==============================================================================
function pokazDodajUzytkownika() {
    stopTimer();
    frozenView = activeView;
    ukryjMenu();
    pokazProgres();
    setTimeout(function () {
        initDodajUzytk();
        ukryjProgres();
        pokazElement("szyba,okno_dodaj_uzytk");
        $('#grupa').focus();
    }, 1);
}

//------------------------------------------------------------------------------
function ukryjDodajUzytkownika() {
    activateTimer(frozenView);
    ukryjElement("szyba,okno_dodaj_uzytk");
    if ($('#form_zapomnialem').css("display") != "none")
        ukryjZapomnialem();
}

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

//==============================================================================
function pokazWyborPlikow() {
    var wyborPlikow = $('#wybor_plikow');
    $(wyborPlikow).val('');
    $(wyborPlikow).trigger('click');
}
