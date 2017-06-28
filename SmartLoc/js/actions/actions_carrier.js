//==============================================================================
function addFormFieldActions() {
    // ta metoda musi być, jest wywoływana przez wspólną funkcję init
    // będzie pusta dopóki nie pojawi się formularz dla klienta zawierający pola z obsługą
}

//==============================================================================//==============================================================================
function addActions(type) {
    switch (type) {
        case "listaSamochodow":
        {
            Array.from(document.getElementById("samoch_lista_body").children).forEach(dodajAkcjeListySamochodow);
            break;
        }
        case "listaWiadomosci":
        {
            Array.from(document.getElementsByClassName("wiadom_zdjecie")).forEach(dodajAkcjeListyWiadomosci);
            Array.from(document.getElementsByClassName("wiadom_tresc")).forEach(dodajAkcjeTekstuWiadomosci);
            break;
        }
    }
}

//------------------------------------------------------------------------------
function addButtonActions() {
    var button_acts = [

        // ekran samochody
        ["prz_sam_pozycja", wyslijPodajPoz],
        ["prz_sam_wiadomosc", pokazWiadomosc],
        ["prz_sam_odswiez", tworzListeSamoch],

        // ekran trasa
        ["prz_wiad_akcje", ],
        ["prz_wiad_mapa", schowajZdjecie],
        ["prz_wiad_samochody", pokazSamochody],

//        // okno kolory
//        ["prz_szary", kolorSzary],
//        ["prz_zielony", kolorZielony],
//        ["prz_rozowy", kolorRozowy],
//        ["prz_blekitny", kolorBlekitny],
//        ["prz_kolory_ok", zapiszKolory],
//        ["prz_kolory_anuluj", anulujKolory],

        // okno wiadomość
        ["prz_czy_zal_skonczony", wyslijWiadZal],
        ["prz_czy_rozl_skonczony", wyslijWiadRozl],
        ["prz_wlacz_apk", wyslijWiadWlaczApk],
        ["prz_skontaktuj_sie", wyslijWiadKontakt],
        ["prz_wiad_ok", wyslijWiadomosc],
        ["prz_wiad_anuluj", ukryjWiadomosc],
        ["prz_dodaj_zdjecia", pokazWyborPlikow],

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

    dodajAkcjeZdjeciaDuzego();

    // czyszczenie tekstu wiadomości z niedozwolonych znaków
    $("#wiad_tekst").change(usunZleZnaki);

    // wybór zdjęć do wysłania
    $('#wybor_plikow').change(dodajZdjecia);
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
function dodajAkcjeNagSamochodow(nag) {
    nag.addEventListener('click', sortuj);
    nag.addEventListener('contextmenu', pokazFiltrSamochodow);
}

//------------------------------------------------------------------------------
function dodajAkcjeListySamochodow(wrsz) {
    wrsz.addEventListener('dblclick', pokazPrzebiegZlecenia);
}

//------------------------------------------------------------------------------
function dodajAkcjeListyWiadomosci(foto) {
    foto.addEventListener('dblclick', klikZdjecieWiad);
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
//
////------------------------------------------------------------------------------
//function dodajZdjecia() {
//    var pliki = this.files;
//}
