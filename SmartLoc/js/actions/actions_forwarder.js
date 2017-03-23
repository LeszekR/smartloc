//==============================================================================
function obslugaPolFormularzy() {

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
}

//==============================================================================
function addActions(type) {
    switch (type) {
//        case "init":
//        {
//            Array.from(document.getElementById("samoch_nag_body").children).forEach(dodajAkcjeNagSamochodow);
//            dodajAkcjePrzyciskow();
//            break;
//        }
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
        case "listaZlecen":
        {
            Array.from(document.getElementById("zlec_nag_body").children).forEach(addActionsHeaders);
            Array.from(document.getElementById("zlec_lista_body").children).forEach(addActionsOrderList);
            break;
        }
    }
}

//------------------------------------------------------------------------------
function addButtonActions() {
    var button_acts = [
//        // górny pasek - przyciski
//        ["prz_pl", jezykPl],
//        ["prz_en", jezykEn],
//        ["prz_fr", jezykFr],
//        ["prz_ustawienia", pokazMenu],

        // menu
//        ["prz_zmien_haslo", ],
        ["prz_ust_kontr_aut", ],
        ["prz_alarmy", ],
        ["prz_dodaj_uzytk", pokazDodajUzytkownika],
//        ["prz_kolory", pokazKolory],

        // ekran samochody
//        ["prz_sam_zaznacz", zaznaczChkb],
        ["prz_sam_pozycja", ],
        ["prz_sam_wiadomosc", pokazWiadomosc],
        ["prz_sam_zlecenia", showOrders],
        ["prz_sam_odswiez", refreshMainList],
        // ekran zlecenia
        ["prz_zlec_szukaj", wZasieguZlecenia], // TODO: tymczasowa zmiana
        ["prz_zlec_odswiez", refreshOrderList],
        // ekran trasa
        ["prz_wiad_akcje", ],
        ["prz_wiad_samochody", pokazSamochody],
        ["prz_wiad_mapa", schowajZdjecie],
//        // okno kolory
//        ["prz_szary", kolorSzary],
//        ["prz_zielony", kolorZielony],
//        ["prz_rozowy", kolorRozowy],
//        ["prz_blekitny", kolorBlekitny],
//        ["prz_kolory_ok", zapiszKolory],
//        ["prz_kolory_anuluj", anulujKolory],

        // okno akcje samochodu
        ["prz_wyslij_zlecenie", sendTrpOrder],
        ["prz_zadzwon_kierowca", testUsunOstPozycje], //==> ZMIENIĆ NA DOCELOWĄ: prowizorka
        ["prz_zadzwon_przewoznik", testUsunPozOdbioru], //==> ZMIENIĆ NA DOCELOWĄ: prowizorka
        ["prz_monitoruj_start", testPotwPrzeczyt], //==> ZMIENIĆ NA DOCELOWĄ: prowizorka 
//        ["prz_monitoruj_stop", testCron], //==> ZMIENIĆ NA DOCELOWĄ: prowizorka
        ["prz_monitoruj_stop", testWiadomMobil], //==> ZMIENIĆ NA DOCELOWĄ: prowizorka
        ["prz_sms_aktywacja", sendActivationSms], //==> ZMIENIĆ NA DOCELOWĄ: prowizorka    
        ["prz_akc_sam_anuluj", ukryjAkcjeSamochodu],
        // okno wyślij wiadomość
        ["prz_czy_zal_skonczony", ],
        ["prz_czy_rozl_skonczony", ],
        ["prz_wlacz_apk", ],
        ["prz_skontaktuj_sie", ],
//        ["prz_wiad_ok", testWiadomMobil],
        ["prz_wiad_ok", wyslijWiadomosc],
        ["prz_wiad_anuluj", ukryjWiadomosc],
        ["prz_dodaj_zdjecia", pokazWyborPlikow],
        // okno nowy użytkownik
        // pozostałe przyciski tego okna ustawia 0427_okno_logowanie.js i log_in_html.php
        ["prz_nowy_uzytk_zapisz", zapiszNowyUzytk],
        ["prz_nowy_uzytk_anuluj", ukryjDodajUzytkownika],
//        // filtr samochodów
//        ["prz_filtr_sam_anuluj", ukryjFiltrSamochodow],
//        ["prz_text_combo_1", zamienTekstCombo],
//        ["prz_text_combo_2", zamienTekstCombo],
//        ["prz_text_combo_3", zamienTekstCombo],
//        ["prz_filtr_sam_ok", filtruj],
//        ["prz_filtr_wyczysc_wszystkie", odkryjFiltryAllSamoch],
//        ["prz_wszystkie", odkryjFiltrKolumnySamoch],
//        ["prz_niepuste", ukryjPusteSamoch],
//        ["prz_puste", ukryjPelneSamoch],

        // zdjęcie do wiadomości
        ["prz_poprzednie", zdjeciePoprzednie],
        ["prz_nastepne", zdjecieNastepne],
        ["prz_powieksz", powiekszZdjecie],
        ["prz_zmniejsz", zmniejszZdjecie],
                // dialog
//        ["prz_dialog_ok", ukryjDialog],
    ];

    button_acts.forEach(function (p) {
        var element = document.getElementById(p[0]);
        if (element !== undefined) {
            element.addEventListener('click', p[1]);
        }
    });

    dodajAkcjeZdjeciaDuzego();

    // czyszczenie tekstu wiadomości z niedozwolonych znaków
    $("#wiad_tekst").change(usunZleZnaki);

//    // zaznaczanie kolorem wierszy z wybranym checkboxem
//    $("#samoch_lista_body").find("tr").each(function () {
//        var wrsz = $(this);
//        $(this).find("input[type=checkbox]").change(function () {
//            if ($(this).prop("checked") === true) {
//                wrsz.addClass("zaznaczChkb");
//            }
//            else {
//                wrsz.removeClass("zaznaczChkb");
//            }
//            pokazWiadAdresyN();
//        });
//    });

//    // wybór zdjęć do wysłania
//    $('#wybor_plikow').change(dodajZdjecia);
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

////------------------------------------------------------------------------------
//function dodajAkcjeNagSamochodow(nag) {
//    nag.addEventListener('click', sortuj);
//    nag.addEventListener('contextmenu', pokazFiltrSamochodow);
//}

//------------------------------------------------------------------------------
function addActionsTruckList(row) {
//    wrsz.addEventListener('click', wybierzWiersz);
    row.addEventListener('dblclick', pokazPrzebiegZlecenia);
    row.addEventListener('contextmenu', pokazAkcjeSamochodu);
}

//------------------------------------------------------------------------------
function dodajAkcjeListyWiadomosci(row) {
    row.addEventListener('dblclick', klikZdjecieWiad);
}

//------------------------------------------------------------------------------
function dodajAkcjeTekstuWiadomosci(row) {
    row.addEventListener('dblclick', showMessage);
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
function wybierzZlecenie(e) {
    zlecenieWybrane = dajNrZlecenia(e);
    if (!$("#okno_wiadomosc").hasClass("ukryj"))
        ustawAdresyWiadomosc();
}

//------------------------------------------------------------------------------
function addActionsOrderList(row) {
    row.addEventListener('click', wybierzZlecZListy);
}

//------------------------------------------------------------------------------
function sendTrpOrder() {
//    ajaxPost(wynikZapytBazy, '../php/msg_office\send_trp_order.php', false, 'nr_zlec_naszego=' + zlecenieWybrane);

    var daneWyslij = new FormData();
    daneWyslij.append('nr_zlec_naszego', zlecenieWybrane);

    // wysłanie do serwera
    $.ajax(
            {
                type: 'POST',
                url: '../php/msg_office\send_trp_order.php',
                data: daneWyslij,
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy
            });
}
