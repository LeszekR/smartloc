var wiadZrodlowa;


//------------------------------------------------------------------------------
function pokazZdjecie(powiazanaWiadomosc) {
    wiadZrodlowa = powiazanaWiadomosc;

    var zdjecie = dane_wiad[powiazanaWiadomosc.wiersz_dane_wiad]["plik"];
    zdjecie = zdjecie.replace(/-m\./, '\.');

    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");

    wstawZdjecie(canvasElem, zdjecie, adrZdjecDuzych, 'zmiescCale');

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

//------------------------------------------------------------------------------
function zmienZdjecie(szukajNaprzod) {
    var wiadZrod;
    
    if (szukajNaprzod) {
        wiadZrod = wiadZrodlowa.parentNode.nextSibling;
        while (wiadZrod != null && wiadZrod.children[0].children[1] == null)
            wiadZrod = wiadZrod.nextSibling;

    } 
    else {
        wiadZrod = wiadZrodlowa.parentNode.previousSibling;
        while (wiadZrod != null && wiadZrod.children[0].children[1] == null)
            wiadZrod = wiadZrod.previousSibling;
    }

    if (wiadZrod != null)
        pokazZdjecie(wiadZrod.children[0]);

}

//------------------------------------------------------------------------------
function zdjecieNastepne() {
    zmienZdjecie(true);
}
function zdjeciePoprzednie() {
    zmienZdjecie(false);
}
