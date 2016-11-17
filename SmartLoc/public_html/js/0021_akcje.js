function smartloc_init() {
    slownik = slownik_pl;
    wstawOpisy();
    tworzListeSamoch();
    dodajAkcje("init");
}

//==============================================================================
function ukryjElement(nazwa) {
    var elem = document.getElementById(nazwa);
    elem.classList.add("ukryj");
    elem.classList.remove("pokaz");
}
function pokazElement(nazwa) {
    var elem = document.getElementById(nazwa);
    elem.classList.add("pokaz");
    elem.classList.remove("ukryj");
}

//------------------------------------------------------------------------------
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
}

//------------------------------------------------------------------------------
function dodajAkcjeListySamochodow(wrsz) {
    wrsz.addEventListener('dblclick', pokazPrzebiegZlecenia);
    wrsz.addEventListener('contextmenu', pokazAkcjeSamochodu);
}

//------------------------------------------------------------------------------//------------------------------------------------------------------------------
function dodajAkcjePrzyciskow() {
    var akcje_przyciskow = [
        ["prz_wiad_samochody", pokazSamochody],
        ["prz_pl", jezykPl],
        ["prz_en", jezykEn],
        ["prz_fr", jezykFr],
        ["prz_akc_sam_anuluj", ukryjAkcjeSamochodu]
    ];
    akcje_przyciskow.forEach(function (p) {
        document.getElementById(p[0]).addEventListener('click', p[1]);
    });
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

    var tekst = slownik[indexTekstu].replace("~", "<br>");

    if (element.tagName == "INPUT")
        element.setAttribute("value", tekst);
    else
        element.innerHTML = tekst;
}

//==============================================================================
//------------------------------------------------------------------------------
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


