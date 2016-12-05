var wiadZrodlowa;


//------------------------------------------------------------------------------
function pokazZdjecie(powiazanaWiadomosc) {
    wiadZrodlowa = powiazanaWiadomosc;

    zdj = dane_wiad[powiazanaWiadomosc.wiersz_dane_wiad]["plik"];
    zdj = zdj.replace(/-m\./, '\.');

    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");

    wstawZdjecie(canvasElem, zdj, true);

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
function wstawZdjecie(canvasElem, zdjeciePlik, duze) {
    var zdj = new Image();
    zdj.onload = function () {

        var ramka;

        if (duze) {
            zdjecieDuze = zdj;
            zoomZdjecia = 1;
            ramka = dajElemPoId("zdjecie_tekst");
            canvasElem.width = ramka.width;
            canvasElem.height = ramka.height;
        }

        wyswietlZdjecie(zdj, canvasElem, ramka);
    };

    var pole = '';
    if (!duze)
        pole = "&szer=" + canvasElem.width + "&wys=" + canvasElem.height;

    zdj.src = '../php/0004_daj_zdjecie.php?zdjecie=' + zdjeciePlik + pole;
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
    zoomZdjecia *= 1 + krokZoomZdjecia
    wyswietlZdjecie(zdjecieDuze,
            dajElemPoId("wiadomosc_zdjecie_duze"),
            dajElemPoId("zdjecie_tekst"),
            true);
}

function zmniejszZdjecie() {
    if (zoomZdjecia > 1) {
        zoomZdjecia /= 1 + krokZoomZdjecia
        wyswietlZdjecie(zdjecieDuze,
                dajElemPoId("wiadomosc_zdjecie_duze"),
                dajElemPoId("zdjecie_tekst"),
                true);
    }
}

//------------------------------------------------------------------------------
function skalujZdjecie(e) {
    var e = window.event || e;
    var skala = Math.max(-1, Math.min(1, (e.wheelDelta || -e.detail)));
    if (skala > 0)
        powiekszZdjecie();
    else if (skala < 0)
        zmniejszZdjecie();
    return false;
}

//------------------------------------------------------------------------------
function przesunZdjecie(x, y) {
    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");
    canvasElem.style.left = -xZdjeciePrzesun + 'px';
    canvasElem.style.top = -yZdjeciePrzesun + 'px';
}

//------------------------------------------------------------------------------
function wyswietlZdjecie(zdjecie, canvasElem, ramka, skaluj) {

    if (ramka == undefined)
        ramka = canvasElem;

    var szer = ramka.clientWidth;
    var wys = ramka.clientHeight;

    var zSzer = zdjecie.width;
    var zWys = zdjecie.height;

    // początkowy rozmiar canvas równy ramce w której jest canvas
    var cSzer = szer;
    var cWys = wys;

    // ustawienie proporcji granic zdjęcia na canvas
    if (cSzer / cWys < zSzer / zWys)
        cWys = cSzer * zWys / zSzer;
    else
        cSzer = cWys * zSzer / zWys;

    // rozmiar canvas
    if (skaluj) {

        cSzer = cSzer * zoomZdjecia;
        cWys = cWys * zoomZdjecia;

        if (cSzer > szer)
            canvasElem.width = cSzer;
        if (cWys > wys)
            canvasElem.height = cWys;

    } else {
        canvasElem.width = szer;
        canvasElem.height = wys;
    }

    // wyśrodkowanie zdjęcia
    var cX = 0;
    var cY = 0;
    if (cSzer < szer)
        cX = (szer - cSzer) / 2;
    if (cWys < wys)
        cY = (wys - cWys) / 2;

    // wycentrowanie całego canvas w ramce
//    xZdjeciePrzesun = (cSzer - szer) / 2;
//    yZdjeciePrzesun = (cWys - wys) / 2;
//    przesunZdjecie();

    // wyświetlenie zdjęcia
    var ctx = canvasElem.getContext('2d');
    ctx.clearRect(0, 0, canvasElem.width, canvasElem.height);
    ctx.drawImage(zdjecie, cX, cY, cSzer, cWys);
}
