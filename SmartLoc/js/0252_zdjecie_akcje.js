var wiadZrodlowa;


//------------------------------------------------------------------------------
function pokazZdjecie(powiazanaWiadomosc) {
    wiadZrodlowa = powiazanaWiadomosc;

    zdj = dane_wiad[powiazanaWiadomosc.wiersz_dane_wiad]["plik"];
    zdj = zdj.replace(/-m\./, '\.');

    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");

    wstawZdjecie(canvasElem, zdj, true, true);

    ukryjElement("samoch_mapa");
    ukryjElement("trasa_mapa");
    zdjecie_html.forEach(pokazElement);
}

//------------------------------------------------------------------------------
function schowajZdjecie() {
    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");
    canvasElem.getContext('2d').clearRect(0, 0, canvasElem.width, canvasElem.height);

//    powiazanaWiadomosc = null;
    zdjecie_html.forEach(ukryjElement);
    pokazElement("trasa_mapa");
}

//==============================================================================
function wstawZdjecie(canvasElem, zdjeciePlik, duze, zapamietajZdjecie) {
    var zdj = new Image();
    zdj.onload = function () {
        wyswietlZdjecie(zdj, canvasElem);
    };

    var pole = '';
    if (!duze)
        pole = "&szer=" + canvasElem.width + "&wys=" + canvasElem.height;
    
    zdj.src = '../php/0004_daj_zdjecie.php?zdjecie=' + zdjeciePlik + pole;

    if (zapamietajZdjecie)
        zdjecieDuze = zdj;
}

//------------------------------------------------------------------------------
function zdjecieNastepne() {
    zmienZdjecie(true);
}
function zdjeciePoprzednie() {
    zmienZdjecie(false);
}
function zmienZdjecie(szukajNaprzod) {
    var wiadZrod;

    margines = 0;

    if (szukajNaprzod) {
        wiadZrod = wiadZrodlowa.parentNode.nextSibling;
        while (wiadZrod != null && wiadZrod.children[0].children[1] == null)
            wiadZrod = wiadZrod.nextSibling;
    } else {
        wiadZrod = wiadZrodlowa.parentNode.previousSibling;
        while (wiadZrod != null && wiadZrod.children[0].children[1] == null)
            wiadZrod = wiadZrod.previousSibling;
    }

    if (wiadZrod != null)
        pokazZdjecie(wiadZrod.children[0]);
}

//------------------------------------------------------------------------------
function powiekszZdjecie() {
    margines -= krokZoomZdjecia;
    wyswietlZdjecie(zdjecieDuze, dajElemPoId("wiadomosc_zdjecie_duze"));
}
function zmniejszZdjecie() {
    if (margines < 0) {
        margines += krokZoomZdjecia;
        wyswietlZdjecie(zdjecieDuze, dajElemPoId("wiadomosc_zdjecie_duze"));
    }
}
function zoomZdjecia(powieksz) {
    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");
    var ctx = canvasElem.getContext('2d');

    var skala;

    if (powieksz)
        skala = 1 + krokZoomZdjecia;
    else
        skala = 1 / (1 + krokZoomZdjecia);

    ctx.clearRect(0, 0, canvasElem.width, canvasElem.height);
    ctx.scale(skala, skala);

    var zdj = new Image();
    zdj.src = adrZdjecDuzych + zdj;
    wyswietlZdjecie(zdj, canvasElem, 'przytnij');
}

//------------------------------------------------------------------------------
function wyswietlZdjecie(zdjecie, canvasElem) {

    var szer = canvasElem.clientWidth;
    var wys = canvasElem.clientHeight;

    var cX = 0;
    var cY = 0;
    var cSzer = szer;
    var cWys = wys;

    var zSzer = zdjecie.width;
    var zWys = zdjecie.height;

    if (margines != undefined) {
        cSzer -= 2 * margines;
        cWys -= 2 * margines;
        cX = margines;
        cY = margines;
    }

    if (cSzer / cWys < zSzer / zWys)
        cWys = cSzer * zWys / zSzer;
    else
        cSzer = cWys * zSzer / zWys;

//    if (cSzer < szer)
        cX = (szer - cSzer) / 2;
//    if (cWys < wys)
        cY = (wys - cWys) / 2;

    canvasElem.width = szer;
    canvasElem.height = wys;

    canvasElem.getContext("2d").drawImage(zdjecie, cX, cY, cSzer, cWys);
}

