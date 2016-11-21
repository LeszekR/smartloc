function pokazSamochody(id) {
    samoch_html.forEach(pokazElement);
    wiad_html.forEach(ukryjElement);
	pokazMapeSamochodow();
}

//------------------------------------------------------------------------------
function dajWiadomosc(e) {
    var wiad = e.target;
    while (!wiad.classList.contains("wiadom_wych") && !wiad.classList.contains("wiadom_przych"))
        wiad = wiad.parentNode;
    return wiad;
}

//------------------------------------------------------------------------------
function dajWrszDaneWiad(e) {
    return dajWiadomosc(e).wiersz_dane_wiad;
}

//------------------------------------------------------------------------------
function klikZdjecieWiad(e) {
    pokazZdjecie(dajWiadomosc(e));
}

//------------------------------------------------------------------------------
function pokazZdjecie(powiazanaWiadomosc) {
    var zdjecie = dane_wiad[powiazanaWiadomosc.wiersz_dane_wiad]["plik"];
    zdjecie = zdjecie.replace(/-m\./, '\.');
    
    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");
    
    wstawZdjecie(canvasElem, zdjecie, adrZdjecDuzych, 'zmiescCale');
    
    ukryjElement("samoch_mapa");
    ukryjElement("trasa_mapa");
    pokazElement("wiadomosc_zdjecie_duze");
}

//------------------------------------------------------------------------------
function schowajZdjecie() {
    var canvasElem = dajElemPoId("wiadomosc_zdjecie_duze");
    canvasElem.getContext('2d').clearRect(0,0,canvasElem.width,canvasElem.height);
    
    ukryjElement("wiadomosc_zdjecie_duze");
    pokazElement("trasa_mapa");
}