function pokazSamochody() {
    pokazMapeSamochodow();
    samoch_html.forEach(pokazElement);
    wiad_html.forEach(ukryjElement);
    zdjecie_html.forEach(ukryjElement);
    
    pokazGeofencing(nrZlecTrasy, false);
}

//------------------------------------------------------------------------------
function pokazPrzebiegZlecenia(e) {
    var nrZlecenia = dajNrZlecenia(e);

    tworzListeWiadomosci(nrZlecenia);
    dodajAkcje("listaWiadomosci");
    
    samoch_html.forEach(ukryjElement);
    wiad_html.forEach(pokazElement);
    pokazMapeTrasy(nrZlecenia);
    
    pokazGeofencing(nrZlecenia, true);
}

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

//------------------------------------------------------------------------------


