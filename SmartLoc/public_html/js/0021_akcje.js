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
        ["prz_wiad_mapa", schowajZdjecie],
        ["prz_poprzednie", zdjeciePoprzednie],
        ["prz_nastepne", zdjecieNastepne],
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
function dodajAkcjeListyWiadomosci(foto) {
    foto.addEventListener('dblclick', klikZdjecieWiad);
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

//==============================================================================
function wstawOpisy() {
    Array.from(document.querySelectorAll("[data-tx]")).forEach(wstawOpis);
}
function wstawOpisyElementu(element) {
    Array.from(element.querySelectorAll("[data-tx]")).forEach(wstawOpis);
}
function wstawOpis(element) {
    var indexTekstu = element.dataset.tx;

    //console.log(indexTekstu);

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

//==============================================================================
function wstawZdjecie(canvasElem, zdjecie, katalog, typDopasowania,
                        margines,
                        xLewyGorny, yLewyGorny) {

    var zdj = new Image();

    zdj.onload = function () {
        var x = 0;
        var y = 0;
        var xz = this.width;
        var yz = this.height;
        var szer = canvasElem.clientWidth;
        var wys = canvasElem.clientHeight;
        var xc = szer;
        var yc = wys;

        if (margines != undefined) {
            xc -= 2 * margines;
            yc -= 2 * margines;
            x = margines;
            y = margines;
        }

        if (xLewyGorny != undefined)
            x = xLewyGorny;
        if (yLewyGorny != undefined)
            y = yLewyGorny;

        switch (typDopasowania) {
            case 'zmiescCale':
            {
                if (xc / yc < xz / yz)
                    yc = xc * yz / xz;
                else
                    xc = yc * xz / yz;
                break;
            }
            case 'przytnij':
            {
                // to jest niedokończone
//                var skala = Math.max(xc / xz, yc / yz);
//                xz = xz * skala - 2 * m;
//                yz = yz * skala - 2 * m;
//
//                xc -= 2 * m;
//                yc -= 2 * m;
//                break;
            }
        }
        
        if (xc < szer) x = (szer - xc) / 2;
        if (yc < szer) y = (szer - yc) / 2;
        
        canvasElem.width = szer;
        canvasElem.height = wys;

        canvasElem.getContext("2d").drawImage(this, x, y, xc, yc);
    };

    zdj.src = katalog + zdjecie;
}

