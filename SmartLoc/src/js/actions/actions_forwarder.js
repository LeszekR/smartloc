var wys_zlec_zamkn = 36;


//==============================================================================
function addFormFieldActions() {

    // okno "Dodaj użytkownika"
    new PoleTekstNiepuste('grupa');
    new PoleTekstNiepuste('firma');

    new PoleTekstNiepuste('imie');
    new PoleTekstNiepuste('nazwisko');
    new PoleEmail('mail', 'blad_email');

    new PoleTekstNiepuste('login');
    new PoleHaslo('haslo', 'powtorz_haslo', 'blad_haslo_nowe');
    new PoleHasloPowt('powtorz_haslo', 'blad_haslo_nowe');

    new PoleLogowania('log_login', 'blad_hasla');
    new PoleLogowania('log_haslo', 'blad_hasla');


    // okno "Zlecenia zamknięte"
    new PoleTekstZnaki('zlec_zamkn_nr_nasz', '[^0-9]');
    $('#form_zlec_zamkn .pole_tekst').on('change keyup mouseup paste', validOrdClosed);

    // okno (ekran) "Wiadomość"
    new PoleTekstZnaki('wiad_tekst', niedozwoloneZnakiTx);

}

//==============================================================================
function addActions(type) {
    switch (type) {
        case "listaSamochodow":
        {
            Array.from(document.getElementById("samoch_lista_body").children).forEach(addActionsTruckList);
            break;
        }
        case "listaWiadomosci":
        {
            Array.from(document.getElementsByClassName("wiadom_zdjecie")).forEach(dodajAkcjeListyWiadomosci);
            Array.from(document.getElementsByClassName("wiadom_tresc")).forEach(dodajAkcjeTekstuWiadomosci);
            break;
        }
//        case "listaZlecen":
//        {
//            Array.from(document.getElementById("zlec_nag_body").children).forEach(addActionsHeaders);
//            Array.from(document.getElementById("zlec_lista_body").children).forEach(addActionsOrderList);
//            break;
//        }
    }
}

//------------------------------------------------------------------------------
function addButtonActions() {

    var button_acts = [

        // menu
        ["prz_ust_kontr_aut", ],
        ["prz_alarmy", ],
        ["prz_dodaj_uzytk", pokazDodajUzytkownika],

        // screen trucks
        ["prz_sam_pozycja", wyslijPodajPoz],
        ["prz_sam_wiadomosc", pokazWiadomosc],
//        ["prz_sam_odswiez", refreshMainList],

        ["prz_zlec_otwarte", showOrdUnassig],

        // screen route
        ["prz_wiad_akcje", showTruckActionsButton],
//        ["prz_wiad_samochody", pokazSamochody],
        ["prz_wiad_samochody", showTrucks],
        ["prz_wiad_mapa", ukryjZdjecie],

        // screen orders
        ["prz_zlec_szukaj", showTrucksWithinRange], // TODO: tymczasowa zmiana
        ["prz_zlec_odswiez", makeOrderList],

        // okno akcje samochodu
        ["prz_wyslij_zlecenie", sendTrpOrder],
        ["prz_zamknij_zlecenie", askChangeOrdStatus],

//        ["prz_zadzwon_kierowca", testUsunOstPozycje],     //TODO ==> ZMIENIĆ NA DOCELOWĄ: prowizorka
//        ["prz_zadzwon_kierowca", testSent],      //TODO ==> ZMIENIĆ NA DOCELOWĄ: prowizorka
        ["prz_zadzwon_kierowca", testZadanieHaslaTel], //TODO ==> ZMIENIĆ NA DOCELOWĄ: prowizorka

//        ["prz_zadzwon_przewoznik", testUsunPozOdbioru],     //TODO ==> ZMIENIĆ NA DOCELOWĄ: prowizorka
        ["prz_zadzwon_przewoznik", testWiadomMobil], //TODO ==> ZMIENIĆ NA DOCELOWĄ: prowizorka

//        ["prz_monitoruj_start", testPotwPrzeczyt],        //TODO ==> ZMIENIĆ NA DOCELOWĄ: prowizorka 
//        ["prz_monitoruj_stop", testCron],                 //TODO ==> ZMIENIĆ NA DOCELOWĄ: prowizorka
//        ["prz_monitoruj_stop", testWiadomMobil],          //TODO ==> ZMIENIĆ NA DOCELOWĄ: prowizorka
        ["prz_sms_aktywacja", sendActivationSms], //TODO ==> ZMIENIĆ NA DOCELOWĄ: prowizorka    
        ["prz_akc_sam_anuluj", ukryjAkcjeSamochodu],

        // okno wyślij wiadomość
        ["prz_czy_zal_skonczony", wyslijWiadZal],
        ["prz_czy_rozl_skonczony", wyslijWiadRozl],
        ["prz_wlacz_apk", wyslijWiadWlaczApk],
        ["prz_skontaktuj_sie", wyslijWiadKontakt],
//        ["prz_wiad_ok", testWiadomMobil],
        ["prz_wiad_ok", wyslijWiadomosc],
        ["prz_wiad_anuluj", ukryjWiadomosc],
        ["prz_dodaj_zdjecia", pokazWyborPlikow],

        // okno status adresu zlecenia
        ["prz_adr_status", updStatusAddr],
        ["prz_adr_anuluj", hideAddrStatusWindow],

        // okno nowy użytkownik
        // pozostałe przyciski tego okna ustawia 0427_okno_logowanie.js i log_in_html.php
        ["prz_nowy_uzytk_zapisz", zapiszNowyUzytk],
        ["prz_nowy_uzytk_anuluj", ukryjDodajUzytkownika],

        // zdjęcie do wiadomości
        ["prz_poprzednie", zdjeciePoprzednie],
        ["prz_nastepne", zdjecieNastepne],
        ["prz_powieksz", powiekszZdjecie],
        ["prz_zmniejsz", zmniejszZdjecie],
    ];

    button_acts.forEach(function (p) {
        var element = document.getElementById(p[0]);
        if (element !== undefined) {
            element.addEventListener('click', p[1]);
        }
    });


    // *********************************************************************
    // TODO - usunąć po testach
    dajElemPoId('prz_zadzwon_kierowca').value = 'MOCK: Wyślij żądanie hasła do serwera';
    dajElemPoId('prz_zadzwon_przewoznik').value = 'MOCK: Wyślij wiadomość z telefonu';
    // *********************************************************************

    dodajAkcjeZdjeciaDuzego();

//    // czyszczenie tekstu wiadomości z niedozwolonych znaków
//    $("#wiad_tekst").change(usunZleZnaki);

    // akcja przesuwania okna statusu adresu zlecenia przy zmianie powiększenia GUI
    window.addEventListener('resize', positionWindAddrStatus);
    var prawa = dajElemPoId('prawa');
    dajElemPoId('prawa').onresize = positionWindAddrStatus;
//    dajElemPoId('prawa').addEventListener('resize', positionWindAddrStatus);
}

//------------------------------------------------------------------------------
function dodajAkcjeZdjeciaDuzego() {
    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");
    canvasElem.addEventListener('mousewheel', skalujZdjecie);
    canvasElem.addEventListener('mousedown', zdjecieMouseDown);
    canvasElem.addEventListener('mousemove', zdjecieMouseMove);
    canvasElem.addEventListener('mouseup', zdjecieMouseUp);
    canvasElem.addEventListener('mouseout', zdjecieMouseOut);
}

//------------------------------------------------------------------------------
function addActionsTruckList(row) {
    row.addEventListener('dblclick', pokazPrzebiegZlecenia);
    row.addEventListener('contextmenu', pokazAkcjeSamochodu);
}

//------------------------------------------------------------------------------
function dodajAkcjeListyWiadomosci(row) {
    row.addEventListener('dblclick', klikZdjecieWiad);
}

//------------------------------------------------------------------------------
function dodajAkcjeTekstuWiadomosci(row) {
    row.addEventListener('dblclick', showMessageText);
}

//------------------------------------------------------------------------------
function dodajAkcjeMapyTrasy() {
    var divMapa = dajElemPoId("trasa_mapa");
    divMapa.addEventListener('mousedown', routeMapMouseDown);
    divMapa.addEventListener('mousemove', routeMapMouseMove);
    divMapa.addEventListener('mouseup', routeMapMouseUp);
    divMapa.addEventListener('mouseout', routeMapOut);
}

//------------------------------------------------------------------------------
function dodajZdjecia() {
    var pliki = this.files;
}

//------------------------------------------------------------------------------
function addActionsOrderList(row) {
    row.addEventListener('click', wybierzZlecZListy);
}

//------------------------------------------------------------------------------
function sendTrpOrder() {

    var daneWyslij = new FormData();
    daneWyslij.append('nr_zlec_naszego', currentOrderId);

    // wysłanie do serwera
    postSendTrpOrder(daneWyslij);
}
