//------------------------------------------------------------------------------
function pokazPrzebiegZlecenia(e) {
    stopTimer();
    var orderId = dajNrZlecenia(e);
    showRoute();
    refreshRouteView(orderId, false);
    timer = setInterval(refreshRouteView, refreshInterval, orderId, true);
}
    
//------------------------------------------------------------------------------
function refreshRouteView(orderId, refresh) {
    tworzListeWiadomosci(orderId, refresh);
    pokazMapeTrasy(orderId);
    pokazGeofencing(orderId, refresh);
}

//------------------------------------------------------------------------------
function dajPozycje(nr_pozycji) {
    var pozycja;
    for (var i in dane_poz) {
        pozycja = dane_poz[i];
        if (pozycja.id == nr_pozycji)
            return pozycja;
    }
    return null;
}

//------------------------------------------------------------------------------
function tworzListeWiadomosci(nr_zlecenia, refresh) {

    if (refresh) {
        var positionsCount = dane_poz.length
        var messagesCount = dane_wiad.length
    }

    // pobranie danych zlecenia
    dajPozycjeAll(nr_zlecenia, refresh);
    dajAdresy(nr_zlecenia, refresh);
    dajWiadomosci(nr_zlecenia, refresh);

    // stop if there is nothing new to show
    if (refresh) {
        if (positionsCount == dane_poz.length && messagesCount == dane_wiad.length) {
            return; // No new data
        }
    }
    
    // zapamiętanie nr zlecenia dla geofencingu
    nrZlecTrasy = nr_zlecenia;

    // usunięcie poprzednich wiadoości
    document.getElementById("wiadom_lista").innerHTML = "";

    // pobranie zlecenia wybranego z listy przez użytkownika
    var zlec;
    for (var i = 0; i < dane_sam.length; i++) {
        zlec = dane_sam[i];
        if (zlec["nr_zlec_naszego"] == nr_zlecenia) {
            break;
        }
    }

    // pobranie miejsc i terminów załadunku i rozładunku
    var zalad = "";
    var rozlad = "";

    dane_adr.forEach(function (miejsce) {
        if (miejsce["zal_rozl"] == "zal")
            zalad = zalad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
        else
            rozlad = rozlad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
    });
    zalad.slice(1, zalad.length - 4);
    rozlad.slice(1, rozlad.length - 4);


    var zalad_termin = dajTekstDaty(zlec["zalad_termin"]);
    var rozlad_termin = dajTekstDaty(zlec["rozlad_termin"]);


    // wstawienie danych zlecenia do nagłówków wiadomości
    htmlWiadomosci(zlec, nr_zlecenia, zalad_termin, rozlad_termin, zalad, rozlad);


    // utworzenie elementów DOM dla wszystkich wiadomości
    var w;
    var kierunek;
    var autor;
    var zdjecie;
    var n_poz, o_poz, c_poz;
    var n_czas, o_czas, c_czas;
    var o_tlo, c_tlo;
    var czerwona = " alarm";

    for (var i = 0; i < dane_wiad.length; i++) {
        w = dane_wiad[i];

        // wiadomość do/od kierowcy, autor wiadomości
        kierunek = w.od_kier == 0 ? "wiadom_wych" : "wiadom_przych";
        autor = w.nadaw;
        zdjecie = w.plik;

        // pobranie czasów nadania, odbioru, przeczytania wiadomości
        n_czas = dajTekstDatyPozycji(w.n_poz);
        o_czas = dajTekstDatyPozycji(w.o_poz);
        c_czas = dajTekstDatyPozycji(w.c_poz);

        o_tlo = (o_czas === "" ? czerwona : "");
        c_tlo = (c_czas === "" ? czerwona : "");

        // utworzenie pojedynczej wiadomości

        // czasy i autor wiadomości - wchodzą przez float:right dlatego odwrotna kolejność
        var divPrzeczytana = newNode("div", ["class", "wiadom_czasy" + c_tlo]);
        var hPrzeczytanaTx = newNode("h5", ["data-tx", "przeczytana"]);
        var hPrzeczytanaCzas = newNode("h4", ["class", "wiad_czas_tx"]);
        hPrzeczytanaCzas.innerHTML = c_czas;
        dodajWezly(divPrzeczytana, hPrzeczytanaTx, hPrzeczytanaCzas);

        var divOdebrana = newNode("div", ["class", "wiadom_czasy" + o_tlo]);
        var hOdebranaTx = newNode("h5", ["data-tx", "odebrana"]);
        var hOdebranaCzas = newNode("h4", ["class", "wiad_czas_tx"]);
        hOdebranaCzas.innerHTML = o_czas;
        dodajWezly(divOdebrana, hOdebranaTx, hOdebranaCzas);

        var divNadana = newNode("div", ["class", "wiadom_czasy"]);
        var hNadanaTx = newNode("h5", ["data-tx", "nadana"]);
        var hNadanaCzas = newNode("h4", ["class", "wiad_czas_tx"]);
        hNadanaCzas.innerHTML = n_czas;
        dodajWezly(divNadana, hNadanaTx, hNadanaCzas);

        var divAutor = newNode("div", ["class", "wiadom_autor"]);
        var hAutorTx = newNode("h5", ["data-tx", "autor"]);
        var hAutorAutor = newNode("h4", ["class", "wiad_autor_tx"]);
        hAutorAutor.innerHTML = autor;
        dodajWezly(divAutor, hAutorTx, hAutorAutor);

        var divWiadomInfo = newNode("div", ["class", "wiadom_info"]);
        dodajWezly(divWiadomInfo, divPrzeczytana,
                divOdebrana,
                divNadana,
                divAutor);


        // tekst i zdjęcie wiadomości
        var divWiadomTrescZdjecie = newNode("div", ["class", "wiadom_tresc_zdjecie"]);

        if (zdjecie != "") {
            var divWiadomTresc = newNode("div", ["class", "wiadom_tresc wiadom_waska"]);

            var canvZdjecieWiad = newNode("canvas", ["class", "wiadom_zdjecie"]);
            wstawZdjecie(canvZdjecieWiad, zdjecie, false);
            dodajWezly(divWiadomTrescZdjecie, divWiadomTresc, canvZdjecieWiad);

        } else {
            var divWiadomTresc = newNode("div", ["class", "wiadom_tresc wiadom_szeroka"]);
            dodajWezly(divWiadomTrescZdjecie, divWiadomTresc);
        }
        divWiadomTresc.innerHTML = w.tresc;


        // wstawienie treści ze zdjęciem  +  czasów z autorem
        var wiad = newNode("div", ["id", "wiad_" + w.id_wiad], ["class", kierunek]);
        dodajWezly(wiad, divWiadomTrescZdjecie, divWiadomInfo);


        // wstawienie gotowej wiadomości do ramki elementu listy wiadomości
        var wiadomosc = newNode("div", ["class", "wiadomosc"]);
        wiadomosc.appendChild(wiad);

        dane_wiad[i]["wiadomosc"] = wiad;
        wiad["wiersz_dane_wiad"] = i;
        document.getElementById("wiadom_lista").appendChild(wiadomosc);
    }

    // wstawienie opisów
    wstawOpisyElementu(wiadom_lista);
    
    // actions
    addActions("listaWiadomosci");
}

//------------------------------------------------------------------------------
function dajTekstDatyPozycji(id_pozycji) {
    if (id_pozycji == "")
        return "";
    else
        return dajTekstDaty(dajPozycje(id_pozycji).t);
}

//------------------------------------------------------------------------------
// pobranie miejsc i terminów załadunku i rozładunku
//function dajZaladRozlad(nr_zlecenia) {
//    
//    dajAdresy(nr_zlecenia, false);
//
//    var zalad = "";
//    var rozlad = "";
//
//    dane_adr.forEach(function (miejsce) {
//        if (miejsce["zal_rozl"] == "zal")
//            zalad = zalad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
//        else
//            rozlad = rozlad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
//    });
//    zalad.slice(1, zalad.length - 4);
//    rozlad.slice(1, rozlad.length - 4);
//    
//    return {zalad:zalad, rozlad:rozlad};
//}
