var openedDialogs = 0;

//==============================================================================
function pokazElement(nazwa, centrujOkno = true) {
    var elementy = nazwa.split(",");
    pokazElementy(elementy, centrujOkno, false);
}
function pokazElementy(elementy, centrujOkno, jquer = true) {
    for (var i = 0; i < elementy.length; i++)
        pokazJedenElem(elementy[i], centrujOkno, jquer);
}

//------------------------------------------------------------------------------
function ukryjElement(nazwa) {
    var elementy = nazwa.split(",");
    ukryjElementy(elementy, false);
}
function ukryjElementy(elementy, jquer = true) {
    for (var i = 0; i < elementy.length; i++)
        ukryjJedenElem(elementy[i], jquer);
}

//------------------------------------------------------------------------------
function pokazJedenElem(nazwa, centrujOkno, jquer) {
    if (nazwa === 'szyba')
        openedDialogs++;

    if (jquer)
        $('#' + nazwa).show();
    else
        document.getElementById(nazwa).classList.remove("ukryj");

    if (nazwa.indexOf('okno') > -1 && centrujOkno)
        setTimeout(centrujElement(nazwa), 1);
}

//------------------------------------------------------------------------------
function ukryjJedenElem(nazwa, jquer) {
    if (nazwa === 'szyba') {
        openedDialogs--;
        if (openedDialogs > 0)
            return;
    }
    if (jquer)
        $('#' + nazwa).hide();
    else
        document.getElementById(nazwa).classList.add("ukryj");
}

//==============================================================================
function centrujElement(nazwa) {
    var elem = document.getElementById(nazwa);

    var szer = elem.offsetWidth;
    var szerEkr = document.body.clientWidth;

    var wys = elem.offsetHeight;
    var wysEkr = document.body.clientHeight;

    elem.style.left = (szerEkr - szer) / 2 + 'px';
    elem.style.top = (wysEkr - wys) / 2 + 'px';
}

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
    activateView("currentOrders");
    ukryjMenuZlecZamkn();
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
    activateView("route");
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

        activateView("unassignedOrders");
        ukryjDialog();
    }, 1);
}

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
    pokazElement("szyba,okno_filtr_samochodow", false);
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
    pokazElement("szyba,okno_menu", false);
}
//------------------------------------------------------------------------------
function ukryjMenu() {
    ukryjElement("szyba,okno_menu");
}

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

//==============================================================================
function pokazDodajUzytkownika() {
    stopTimer();
    frozenView = actiView;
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
function ukryjDodajUzytkownika(tx) {
    activateView(frozenView);
    ukryjElement("szyba,okno_dodaj_uzytk");
    if ($('#form_zapomnialem').css("display") != "none")
        ukryjZapomnialem();
    dialog(tx);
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

////==============================================================================
//function dajSzer(nazwa) {
//    var di = dajElemPoId(nazwa);
//    var szer = di.style.width;
//    
//    if (szer.substr(szer.length - 1, 1) === '%')
//        return document.body.clientWidth * parseInt(szer.substr(0, szer.length - 1));
//    else if (szer.substr(szer.length - 2, 2) === 'px')
//        return parseInt(szer.substr(0, szer.length - 2));
//    else if (szer.substr(szer.length - 2, 2) === 'rem') {
//        return parseInt(szer.substr(0, szer.length - 3)) * parseFloat(getComputedStyle(di).fontSize);
//    }
//    return null;
//}