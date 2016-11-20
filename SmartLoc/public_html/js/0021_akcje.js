function smartloc_init() {
    slownik = slownik_pl;
    wstawOpisy();
    tworzListeSamoch();
    dodajAkcje("init");
}

//------------------------------------------------------------------------------
function dodajAkcjePrzyciskow() {
    var akcje_przyciskow = [
        ["prz_wiad_samochody", pokazSamochody],
        ["prz_pl", jezykPl],
        ["prz_en", jezykEn],
        ["prz_fr", jezykFr],
        ["prz_akc_sam_anuluj", ukryjAkcjeSamochodu],
//        ["szyba_akcje_samochodu", ukryjAkcjeSamochodu],
        ["prz_filtr_sam_anuluj", ukryjFiltrSamochodow],
//        ["szyba_filtr_samochodow", ukryjFiltrSamochodow],
        ["prz_text_combo_1", zamienTekstCombo],
        ["prz_text_combo_2", zamienTekstCombo],
        ["prz_text_combo_3", zamienTekstCombo],
        ["prz_filtr_sam_ok", filtruj],
        ["prz_filtr_wyczysc_wszystkie", odkryjFiltryAllSamoch],
        ["prz_wszystkie", odkryjFiltrKolumnySamoch],
        ["prz_niepuste", ukryjPusteSamoch],
        ["prz_puste", ukryjPelneSamoch],
    ];
    akcje_przyciskow.forEach(function (p) {
        document.getElementById(p[0]).addEventListener('click', p[1]);
    });
}

//==============================================================================
function dajElemPoId(id) {
    return document.getElementById(id);
}

//------------------------------------------------------------------------------
// aby szukać rekurncyjnie w głębych wartwach DOM tego elementu podaj jako argumenty
// wszystkie pośrednie dzieci łączące z szukanym elementem
function dajDzieckoPoId(parentElem, id) {
    var chldr = parentElem.children;
    var n = arguments.length;

    var test = [1, 3, 5, 8];
    test = test.splice(2, test.length);

    for (var i in chldr)
        // jeżeli dziecko jest bezpośrednim potomkiem parenta
        if (chldr[i].id == id) {

            // wejście w głąb drzewa i szukanie dalej, jeżeli podano dalsze argumenty
            if (n > 2) {
                var dz = chldr[i];
                var arg = [...arguments];
                arg = arg.splice(2, n);
                return dajDzieckoPoId(chldr[i], [...arguments].splice(2, n));
            } 
            else
                return chldr[i];
        }
    return null;
}

//==============================================================================
function pokazElement(nazwa) {
    var elem = document.getElementById(nazwa);
    elem.classList.add("pokaz");
    elem.classList.remove("ukryj");
}
function ukryjElement(nazwa) {
    var elem = document.getElementById(nazwa);
    elem.classList.add("ukryj");
    elem.classList.remove("pokaz");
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
            Array.from(document.getElementById("samoch_lista_body").children).forEach(dodajAkcjeListySamochodow);
    }
}

//------------------------------------------------------------------------------
function dodajAkcjeNagSamochodow(nag) {
    nag.addEventListener('click', sortuj);
    nag.addEventListener('contextmenu', pokazFiltrSamochodow);
}

//------------------------------------------------------------------------------
function dodajAkcjeListySamochodow(wrsz) {
    wrsz.addEventListener('dblclick', pokazPrzebiegZlecenia);
    wrsz.addEventListener('contextmenu', pokazAkcjeSamochodu);
}

//------------------------------------------------------------------------------
function jezykPl() {
    slownik = slownik_pl;
    wstawOpisy();
}
function jezykEn() {
    slownik = slownik_en;
    wstawOpisy();
}
function jezykFr() {
    slownik = slownik_fr;
    wstawOpisy();
}

//------------------------------------------------------------------------------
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
        czas = new Date(parseInt(data) * 60000);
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

