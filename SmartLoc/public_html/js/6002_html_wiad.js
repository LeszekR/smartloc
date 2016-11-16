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
		
        15078: wiadomosci_15078,
        15118: wiadomosci_15118,
        15160: wiadomosci_15160,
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
		
        15078: pozycje_15078,
        15118: pozycje_15118,
        15160: pozycje_15160,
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
		
        15078: adresy_15078,
        15118: adresy_15118,
        15160: adresy_15160,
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


    // utworzenie html zawierającego listę wiadomości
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
        
        if (o_czas === "               " ) 
            o_tlo = czerwona;
        else
            o_tlo = "";

        if (c_czas === "               " ) 
            c_tlo = czerwona;
        else
            c_tlo = "";

        // utworzenie html
        html = html + '<div class=\"wiadomosc\">\n';
        html = html + '<div id=\"wiad_' + w.id_wiad + '\" class=\"' + kierunek + '\">\n';

        html = html + '<div class=\"wiadom_tresc\">\n';
        html = html + w.tresc + '\n';
        html = html + '</div>\n';

        html = html + '<div class=\"wiadom_info\">\n';

        html = html + '<div class=\"wiadom_czasy' + c_tlo + '\">\n';
        html = html + '<h5 data-tx=\"przeczytana\"></h5>\n';
        html = html + '<h4 class=\"wiad_czas_tx\">' + c_czas + '</h4>\n';
        html = html + '</div>\n';

        html = html + '<div class=\"wiadom_czasy' + o_tlo + '\">\n';
        html = html + '<h5 data-tx=\"odebrana\"></h5>\n';
        html = html + '<h4 class="\wiad_czas_tx\">' + o_czas + '</h4>\n';
        html = html + '</div>\n';

        html = html + '<div class=\"wiadom_czasy\">\n';
        html = html + '<h5 data-tx=\"nadana\"></h5>\n';
        html = html + '<h4 class="wiad_czas_tx">' + n_czas + '</h4>\n';
        html = html + '</div>\n';

        html = html + '<div class=\"wiadom_autor\">\n';
        html = html + '<h5 data-tx=\"autor\"></h5>\n';
        html = html + '<h4 class="wiad_autor_tx">' + autor + '</h4>\n';
        html = html + '</div>\n';

        html = html + '</div>\n';
        html = html + '</div>\n';
        html = html + '</div>\n';
    }

    var wiad_lista = document.getElementById("wiadom_lista");
    wiad_lista.innerHTML = html;
    wstawOpisyElementu(wiad_lista);

//    var n = document.createNode("h5");
//    n.addChild.document.createTextxNode ....
// wszystko ustawić we właściwościch tego węzła
}

//------------------------------------------------------------------------------
function dajTekstDatyPozycji(id_pozycji) {
    if (id_pozycji == "")
        return "               ";
    else
        return dajTekstDaty(dajPozycje(id_pozycji).t);
}


