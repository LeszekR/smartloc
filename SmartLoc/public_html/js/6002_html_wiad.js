//------------------------------------------------------------------------------
// ==> TU WSTAWIĆ POBRANIE WIADOMOŚCI JSON Z SERWERA
function dajWiadomosci(nr_zlecenia) {
    var wiadTest = {
        1600059: wiadomosci_1600059,
        1600078: wiadomosci_1600078,
        1600084: wiadomosci_1600084,
        1600118: wiadomosci_1600118,
        1600132: wiadomosci_1600132,
        1600158: wiadomosci_1600158,
        1600153: wiadomosci_1600153,
        1600160: wiadomosci_1600160,
        1600155: wiadomosci_1600155,
    }
    return JSON.parse(wiadTest[nr_zlecenia]).wiadomosci;
}

//------------------------------------------------------------------------------
// ==> TU WSTAWIĆ POBRANIE HISTORII POZYCJI JSON Z SERWERA
function dajHistoriePozycji(nr_zlecenia) {
    var pozTest = {
        1600059: pozycje_1600059,
        1600078: pozycje_1600078,
        1600084: pozycje_1600084,
        1600118: pozycje_1600118,
        1600132: pozycje_1600132,
        1600158: pozycje_1600158,
        1600153: pozycje_1600153,
        1600160: pozycje_1600160,
        1600155: pozycje_1600155,
    }
    return JSON.parse(pozTest[nr_zlecenia]).pozycje;
}


//------------------------------------------------------------------------------
// ==> TU WSTAWIĆ POBRANIE HISTORII POZYCJI JSON Z SERWERA
function dajAdresyZlecenia(nr_zlecenia) {
    var pozTest = {
        1600059: adresy_1600059,
        1600078: adresy_1600078,
        1600084: adresy_1600084,
        1600118: adresy_1600118,
        1600132: adresy_1600132,
        1600158: adresy_1600158,
        1600153: adresy_1600153,
        1600160: adresy_1600160,
        1600155: adresy_1600155,
    }
    return JSON.parse(pozTest[nr_zlecenia]).adresy;
}

//------------------------------------------------------------------------------
function dajPozycje(nr_pozycji) {
    var pozycja;
    for (var i in dane_poz) {
        pozycja = dane_poz[i];
        if (pozycja.id == nr_pozycji)
            return pozycja;
    }
    console.log(nr_pozycji);
    return null;
}

//------------------------------------------------------------------------------
function tworzListeWiadomosci(nr_zlecenia) {

    // pobranie danych zlecenia
    dane_wiad = dajWiadomosci(nr_zlecenia);
    dane_poz = dajHistoriePozycji(nr_zlecenia);
    dane_adr = dajAdresyZlecenia(nr_zlecenia);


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

    zalad_termin = dajTekstDaty(zlec["zalad_termin"]);
    rozlad_termin = dajTekstDaty(zlec["rozlad_termin"]);


    // wstawienie danych zlecenia do div nad listą wiadomości
    document.getElementById("nr_zlec_naszego").innerHTML = nr_zlecenia;
    document.getElementById("przewoznik").innerHTML = zlec["przewoznik"];
    document.getElementById("klient").innerHTML = zlec["klient"];
    document.getElementById("nr_zlec_klienta").innerHTML = zlec["nr_zlec_klienta"];
    document.getElementById("kierowca").innerHTML = zlec["kierowca"];
    document.getElementById("sam_nr_rej").innerHTML = zlec["sam_nr_rej"];
    document.getElementById("nacz_nr_rej").innerHTML = zlec["sam_nr_rej"];
    document.getElementById("zal_termin").innerHTML = zalad_termin;
    document.getElementById("rozl_termin").innerHTML = rozlad_termin;
    document.getElementById("zal_miasto").innerHTML = zalad;
    document.getElementById("rozl_miasto").innerHTML = rozlad;


    // utworzenie elementów DOM dla wszystkich wiadomości
    var w;
    var kierunek;
    var autor;
    var n_poz, o_poz, c_poz;
    var n_czas, o_czas, c_czas;
    var o_tlo, c_tlo;
    var czerwona = " tloCzerwone";
    var html = '';

    for (var i = 0; i < dane_wiad.length; i++) {
        w = dane_wiad[i];

        kierunek = w.do_kier == 1 ? "wiadom_wych" : "wiadom_przych";
        autor = w.nadaw;

        // pobranie czasów nadania, odbioru, przeczytania wiadomości
        n_czas = dajTekstDatyPozycji(w.n_poz);
        o_czas = dajTekstDatyPozycji(w.o_poz);
        c_czas = dajTekstDatyPozycji(w.c_poz);

        o_tlo = (o_czas === "" ? "" : czerwona);
        c_tlo = (c_czas === "" ? "" : czerwona);

        if (o_czas === "               ")
            o_tlo = czerwona;
        else
            o_tlo = "";

        if (c_czas === "               ")
            c_tlo = czerwona;
        else
            c_tlo = "";

        // utworzenie pojedynczej wiadomości
                    var przeczytana = nowyWezel("div", ["class", "wiadom_czasy" + c_tlo]);
                        var przeczytana_tx = nowyWezel("h5", ["data-tx", "przeczytana"]);
                        var przeczytana_czas = nowyWezel("h4", ["class", "wiad_czas_tx"]);
                        przeczytana_czas.innerHTML = c_czas;
                    dodajWezly(przeczytana, przeczytana_tx, przeczytana_czas);

                    var odebrana = nowyWezel("div", ["class", "wiadom_czasy" + o_tlo]);
                        var odebrana_tx = nowyWezel("h5", ["data-tx", "odebrana"]);
                        var odebrana_czas = nowyWezel("h4", ["class", "wiad_czas_tx"]);
                        odebrana_czas.innerHTML = o_czas;
                    dodajWezly(odebrana, odebrana_tx, odebrana_czas);

                    var nadana_tx = nowyWezel("h5", ["data-tx", "nadana"]);
                    var nadana_czas = nowyWezel("h4", ["class", "wiad_czas_tx"]);
                    odebrana_czas.innerHTML = n_czas;

                    var autor = nowyWezel("div", ["class", "wiadom_autor"]);
                        var autor_tx = nowyWezel("h5", ["data-tx", "autor"]);
                        var autor_autor = nowyWezel("h4", ["class", "wiad_autor_tx"]);
                        autor_autor.innerHTML = autor;
                    dodajWezly(autor, autor_tx, autor_autor);
        
                var wiadom_info = nowyWezel("div", ["class", "wiadom_info"]);
                dodajWezly(wiadom_info, przeczytana,
                                            odebrana, 
                                            nadana_czas,
                                            nadana_tx,
                                            autor);
        
                var wiadom_tresc = nowyWezel("div", ["class", "wiadom_tresc"]);
                wiadom_tresc.innerHTML = w.tresc;

            var wiad = nowyWezel("div", ["id", "wiad_" + w.id_wiad], ["class", kierunek]);
            dodajWezly(wiad, wiadom_tresc, wiadom_info);
            
        var wiadomosc = nowyWezel("div", ["class", "wiadomosc"]);
        wiadomosc.appendChild(wiad);

        document.getElementById("wiadom_lista").appendChild(wiadomosc);
    }

    // wstawienie opisów
    wstawOpisyElementu(wiadom_lista);
}

//------------------------------------------------------------------------------
function dajTekstDatyPozycji(id_pozycji) {
    if (id_pozycji == "")
        return "               ";
    else
        return dajTekstDaty(dajPozycje(id_pozycji).t);
}


