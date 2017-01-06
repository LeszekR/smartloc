var kolorGUI = 0;
var nowyKolorGUI;
var zlecenieWybrane;
var wlaczEventy = true;
var zaznaczSamochody = true;
var nZaznaczonych = 0;

//==============================================================================
function smartloc_init() {
    dajSlownik();
    tworzListeSamoch();
    dodajAkcje("init");
    ustawDodajuzytk();
}

//==============================================================================
function dodajAkcje(typ) {
    switch (typ) {
        case "init":
        {
            Array.from(document.getElementById("samoch_nag_body").children).forEach(dodajAkcjeNagSamochodow);
            Array.from(document.getElementById("samoch_lista_body").children).forEach(dodajAkcjeListySamochodow);
            dodajAkcjePrzyciskow();
            break;
        }
        case "listaSamochodow":
        {
            Array.from(document.getElementById("samoch_lista_body").children).forEach(dodajAkcjeListySamochodow);
            break;
        }
        case "listaWiadomosci":
        {
            Array.from(document.getElementsByClassName("wiadom_zdjecie")).forEach(dodajAkcjeListyWiadomosci);
            break;
        }
    }
}

//------------------------------------------------------------------------------
function dodajAkcjePrzyciskow() {
    var akcje_przyciskow = [

        // górny pasek - przyciski
        ["prz_pl", jezykPl],
        ["prz_en", jezykEn],
        ["prz_fr", jezykFr],
        ["prz_ustawienia", pokazMenu],

        // menu
//        ["prz_zmien_haslo", ],
//        ["prz_ust_kontr_aut", ],
//        ["prz_alarmy", ],
        ["prz_dodaj_uzytk", pokazDodajUzytkownika],
        ["prz_kolory", pokazKolory],

        // ekran samochody
        ["prz_sam_zaznacz", zaznaczChkb],
//        ["prz_sam_pozycja", ],
        ["prz_sam_wiadomosc", pokazWiadomosc],
        ["prz_sam_przydz_zlec", wZasieguZlecenia], // TODO: tymczasowa zmiana
        ["prz_sam_odswiez", tworzListeSamoch], // TODO: tymczasowa zmiana

        // ekran trasa
        ["prz_wiad_akcje", ],
        ["prz_wiad_mapa", ],
        ["prz_wiad_samochody", ],

        // okno kolory
        ["prz_szary", kolorSzary],
        ["prz_zielony", kolorZielony],
        ["prz_rozowy", kolorRozowy],
        ["prz_kolory_ok", zapiszKolory],
        ["prz_kolory_anuluj", anulujKolory],

        // okno akcje samochodu
//        ["prz_zadzwon_kierowca", ],
//        ["prz_zadzwon_przewoznik", ],
//        ["prz_monitoruj_start", ],
//        ["prz_monitoruj_stop", ],
//        ["prz_sms_aktywacja", ],

        // okno wiadomość
//        ["prz_czy_zal_skonczony", ],
//        ["prz_czy_rozl_skonczony", ],
//        ["prz_wlacz_apk", ],
//        ["prz_skontaktuj_sie", ],
//        ["prz_wiad_ok", testWiadomMobil],
        ["prz_wiad_ok", wyslijWiadomosc],
        ["prz_wiad_anuluj", ukryjWiadomosc],

        // okno nowy użytkownik
        // pozostałe przycisku tego okna ustawia 0427_okno_logowanie.js i 0010_logowanie_html.php
        ["prz_nowy_uzytk_zapisz", zapiszNowyUzytk],
        ["prz_nowy_uzytk_anuluj", ukryjDodajUzytkownika],

        // dialog
        ["prz_dialog_ok", ukryjDialog],

        ["prz_wiad_samochody", pokazSamochody],
        ["prz_wiad_mapa", schowajZdjecie],

        ["prz_akc_sam_anuluj", ukryjAkcjeSamochodu],

        ["prz_filtr_sam_anuluj", ukryjFiltrSamochodow],
        ["prz_text_combo_1", zamienTekstCombo],
        ["prz_text_combo_2", zamienTekstCombo],
        ["prz_text_combo_3", zamienTekstCombo],
        ["prz_filtr_sam_ok", filtruj],
        ["prz_filtr_wyczysc_wszystkie", odkryjFiltryAllSamoch],
        ["prz_wszystkie", odkryjFiltrKolumnySamoch],
        ["prz_niepuste", ukryjPusteSamoch],
        ["prz_puste", ukryjPelneSamoch],

        ["prz_poprzednie", zdjeciePoprzednie],
        ["prz_nastepne", zdjecieNastepne],
        ["prz_powieksz", powiekszZdjecie],
        ["prz_zmniejsz", zmniejszZdjecie],
//        ["prz_sam_pozycja", atrStat],
//        ["prz_wiad_akcje", atrStat],

    ];
    akcje_przyciskow.forEach(function (p) {
        document.getElementById(p[0]).addEventListener('click', p[1]);
    });

    dodajAkcjeZdjeciaDuzego();

    // czyszczenie tekstu wiadomości z niedozwolonych znaków
    $("#wiad_tekst").change(usunZleZnaki);

    // zaznaczanie kolorem wierszy z wybranym checkboxem
    $("#samoch_lista_body").find("tr").each(function () {
        var wrsz = $(this);
        $(this).find("input[type=checkbox]").change(function () {
            if ($(this).prop("checked") === true) {
                wrsz.addClass("zaznaczChkb");
            }
            else {
                wrsz.removeClass("zaznaczChkb");
            }
            pokazWiadAdresyN();
        });
    });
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
    wrsz.addEventListener('click', wybierzWiersz);
    wrsz.addEventListener('dblclick', pokazPrzebiegZlecenia);
    wrsz.addEventListener('contextmenu', pokazAkcjeSamochodu);
}

//------------------------------------------------------------------------------
function dodajAkcjeListyWiadomosci(foto) {
    foto.addEventListener('dblclick', klikZdjecieWiad);
}

//------------------------------------------------------------------------------
function dodajAkcjeMapyTrasy() {
    var divMapa = dajElemPoId("trasa_mapa");
    divMapa.addEventListener('mousedown', mapaTrasyMouseDown);
    divMapa.addEventListener('mousemove', mapaTrasyMouseMove);
    divMapa.addEventListener('mouseup', mapaTrasyMouseUp);
    divMapa.addEventListener('mouseout', mapaTrasyOut);
}

//------------------------------------------------------------------------------
function jezykPl() {
    dajSlownik('pl');
}
function jezykEn() {
    dajSlownik('en');
}
function jezykFr() {
    dajSlownik('en');
}

//==============================================================================
function dajElemPoId(id) {
    return document.getElementById(id);
}

//------------------------------------------------------------------------------
// aby szukać rekurencyjnie w głębych wartwach DOM tego elementu podaj jako argumenty
// wszystkie pośrednie dzieci łączące z szukanym elementem
// można podać tylko początek szukanego id - funkcja zignoruje numery elementów
// które są podawane na końcu.

function dajDzieckoPoId(parentElem, id) {
    var chldr = parentElem.children;
    var n = arguments.length;

    for (var i in chldr)
        if (chldr[i].id == id) {
            if (n > 2)
                return dajDzieckoPoId(chldr[i], [...arguments].splice(2, n));
            else
                return chldr[i];
        }
    return null;
}

function dajDzieckoPoKlasie(parentElem, kl) {
    var chldr = parentElem.children;
    var n = arguments.length;

    for (var i in chldr)
        if (chldr[i].classList.contains(kl)) {
            if (n > 2)
                return dajDzieckoPoKlasie(chldr[i], [...arguments].splice(2, n));
            else
                return chldr[i];
        }
    return null;
}

////------------------------------------------------------------------------------
//// druga postać - tu należy podawac nazwę i wartość szukanego atrybutu
//// można po przecinkach podać wiele takich zestawów, podobnie jak w funkcji dajDzieckoPoId()
//
//function dajDzieckoPoAtrybucie(parentElem, [atrybut, wartosc]) {
//    var chldr = parentElem.children;
//    var n = arguments.length;
//
//    for (var i in chldr) {
//        var bb = arguments[1][0];
//        var cc = chldr[bb];
//        var dd = arguments[1][1];
//
//        if ((chldr[i].getAttribute[arguments[1][0]]).indexOf(arguments[1][1]) === 0) {
//            if (n > 2)
//                return dajDzieckoPoAtrybucie(chldr[i], [...arguments].splice(2, n));
//            else
//                return chldr[i];
//        }
//    }
//    return null;
//}

//==============================================================================
function pokazElement(nazwa) {
    var elem = document.getElementById(nazwa);
    elem.classList.remove("ukryj");
}
function ukryjElement(nazwa) {
    var elem = document.getElementById(nazwa);
    elem.classList.add("ukryj");
}
//==============================================================================
function wstawOpisy() {
    Array.from(document.querySelectorAll("[data-tx]")).forEach(wstawOpis);
}
function wstawOpisyElementu(element) {
    Array.from(element.querySelectorAll("[data-tx]")).forEach(wstawOpis);
}
function wstawOpis(element) {
    var indexTekstu = element.dataset.tx;

//    console.log(indexTekstu);

    var tekst = slownik[indexTekstu].replace("~", "<br>");

//    console.log(" : " + tekst);

    if (element.tagName == "INPUT")
        element.setAttribute("value", tekst);
    else
        element.innerHTML = tekst;
}

//==============================================================================
function dajTekstDaty(data) {
    if (data == "")
        return "";
    else {
        var czas;
        czas = new Date(parseInt(data) * 1000);
        czas = czas.toLocaleString(parseInt(czas));
        czas = czas.replace(/:..$/, '');
        return czas;
    }
}

//==============================================================================
function nowyWezel(typ) {
    var w = document.createElement(typ);

    for (var i = 1; i < arguments.length; i++)
        w.setAttribute(arguments[i][0], arguments[i][1]);

    return w;
}

//------------------------------------------------------------------------------
function dodajWezly(wezelParent) {
    for (var i = 1; i < arguments.length; i++)
        wezelParent.appendChild(arguments[i])
}

//==============================================================================
function kolorSzary() {
    nowyKolorGUI = 0;
    dajKolory(nowyKolorGUI);
}
function kolorZielony() {
    nowyKolorGUI = 1;
    dajKolory(nowyKolorGUI);
}
function kolorRozowy() {
    nowyKolorGUI = 2;
    dajKolory(nowyKolorGUI);
}

//------------------------------------------------------------------------------
function anulujKolory() {
    if (nowyKolorGUI != kolorGUI) {
        nowyKolorGUI = kolorGUI;
        dajKolory(nowyKolorGUI);
    }
    ukryjKolory();
}
function zapiszKolory() {
    kolorGUI = nowyKolorGUI;
    ukryjKolory();
}

//------------------------------------------------------------------------------
function ustawMotyw() {
    // znalezienie indeksu linku do wymiany
    var head = document.getElementsByTagName("head");
    var i = 0;
    for (var n in head.childNodes)
        if (n.id == "css_kolory")
            break;
        else
            i += 1;

    // stary plik css
    var stary = dajElemPoId("css_kolory");

    // nowy plik css
    var nowy = document.createElement("link");
    nowy.setAttribute("id", "css_kolory");
    nowy.setAttribute("rel", "stylesheet");
    nowy.setAttribute("type", "text/css");
    nowy.setAttribute("href", "../php/0002_kolory.php?kolor=" + nowyKolorGUI);

    head[i].replaceChild(nowy, stary);
}

//------------------------------------------------------------------------------
function atrStat() {
    var idTab = [];
    var a;
    var atrybut = "id";
    $("*").each(function () {
        a = $(this).attr(atrybut);
        if (a != undefined)
            idTab[idTab.length] = a;
    });

    var elem;
    (new Set(idTab)).forEach(function (a) {
        elem = $("*[" + atrybut + "=" + "\"" + a + "\"" + "]");
        if (elem.length > 1)
            console.log(a + " - " + elem.length);
//        else
//            console.log(a + " - pojedynczy"); 
    });

    console.log("liczenie elementów z atrybutem \'" + atrybut + "\' zakończono.")

}

//==============================================================================
// korekta odczytu przycisku myszy w IE
function przyciskMyszy(e) {
    if (!e.which && e.button) {
        if (e.button & 1)
            e.which = 1
        else if (e.button & 4)
            e.which = 2
        else if (e.button & 2)
            e.which = 3
    }
}

//------------------------------------------------------------------------------
// korekta odczytu położenia myszy w IE
function pozycjaMyszy(e) {
    if (e.pageX == null && e.clientX != null) {
        var html = document.documentElement
        var body = document.body

        e.pageX = e.clientX + (html.scrollLeft || body && body.scrollLeft || 0)
        e.pageX -= html.clientLeft || 0

        e.pageY = e.clientY + (html.scrollTop || body && body.scrollTop || 0)
        e.pageY -= html.clientTop || 0
    }
}

//------------------------------------------------------------------------------
function wybierzWiersz(e) {
    zlecenieWybrane = dajNrZlecenia(e);
    if (!$("#okno_wiadomosc").hasClass("ukryj"))
        ustawAdresyWiadomosc();
}

//------------------------------------------------------------------------------
function usunZleZnaki() {
    if (wlaczEventy) {
        var tx = $("#wiad_tekst").val();
        tx = tx.replace(/[<>\b(<?p)\b\b(p?)\b]/gi, '');
        wlaczEventy = false;
        $("#wiad_tekst").text(tx);
        wlaczEventy = true;
    }
}

//------------------------------------------------------------------------------
function zaznaczChkb() {

    // wszystkie widoczne wiersze
    $("#samoch_lista_body").find("tr:not(.ukryj)").each(function () {
        $(this).find("input[type=checkbox]").prop("checked", zaznaczSamochody).change();
    });

    // wszystkie ukryte wiersze
    $("#samoch_lista_body").find("tr.ukryj").each(function () {
        $(this).find("input[type=checkbox]").prop("checked", 'false');
    });

    // zmiana tekstu przycisku
    if (zaznaczSamochody)
        $("#prz_sam_zaznacz").val(slownik["zaden"]);
    else
        $("#prz_sam_zaznacz").val(slownik["wszystkie"]);

    zaznaczSamochody = !zaznaczSamochody;

}

//------------------------------------------------------------------------------
function policzZaznaczone() {
    nZaznaczonych = $("#samoch_lista_body").find("input[type=checkbox]:checked").length;
}

