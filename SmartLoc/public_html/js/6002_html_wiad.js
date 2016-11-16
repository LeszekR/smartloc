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
function dajPozycje(nr_pozycji, dane_poz) {
	for(i in dane_poz){
		var pozycja = dane_poz[i];
		if (pozycja.id == nr_pozycji){
			return pozycja;
		}
	}
	return null;
}

//------------------------------------------------------------------------------
function tworzListeWiadomosci (nr_zlecenia) {

    var zlec;
    for (var i = 0; i < dane_sam.length; i++) {
        zlec = dane_sam[i]; 
        if (zlec["nr_zlec_naszego"] == nr_zlecenia) {
            break;
        }
    }

    dane_wiad = dajWiadomosci(nr_zlecenia);
    dane_poz = dajHistoriePozycji(nr_zlecenia);
    dane_adr = dajAdresyZlecenia(nr_zlecenia);
    
    var zalad = "";
    var rozlad = "";
    
    dane_adr.forEach(function(miejsce) {
        if (miejsce["zal_rozl"] == "zal")
            zalad = zalad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";        
        else
            rozlad = rozlad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";        
    });
    zalad.slice(1, zalad.length - 4);
    rozlad.slice(1, rozlad.length - 4);
  
  
    var zalad_termin = zlec["zalad_termin"];
    if (zalad_termin != "") zalad_termin = dajTekstDaty(zalad_termin);
 
    var rozlad_termin = zlec["zalad_termin"];
    if (rozlad_termin != "") rozlad_termin = dajTekstDaty(rozlad_termin);
    
    
    document.getElementById("nr_zlec_naszego").innerHtml = nr_zlecenia;
    document.getElementById("przewoznik").innerHTML = zlec["przewoznik"];
    document.getElementById("klient").innerHTML = zlec["klient"];
    document.getElementById("nr_zlec_klienta").innerHTML = zlec["nr_zlec_klienta"];
    document.getElementById("kierowca").innerHTML = zlec["kierowca"];
    document.getElementById("sam_nr_rej").innerHTML = zlec["sam_nr_rej"];
    document.getElementById("nacz_nr_rej").innerHTML = zlec["sam_nr_rej"];
    document.getElementById("zal_termin").innerHTML = zalad_termin;
    document.getElementById("rozl_termin").innerHTML = rozlad_termin;
//    document.getElementById("zal_kod").innerHTML = zalad;
    document.getElementById("zal_miasto").innerHTML = zalad;
//    document.getElementById("rozl_kod").innerHTML = rozlad;
    document.getElementById("rozl_miasto").innerHTML = rozlad;

    
    var w;
    
    var kierunek;
    var autor;
    
    var n_poz, o_poz, c_poz;
    var n_czas, o_czas, c_czas;
    
    var html = '';
    
    for (var i = 0; i < dane_wiad.length; i++) {
        w = dane_wiad[i];

        kierunek = w.do_kier == 1 ? "wiadom_wych" : "wiadom_przych";
        autor = w.nadaw;

        n_poz = w.n_poz;
        o_poz = w.o_poz;
        c_poz = w.c_poz;
        
        if (n_poz != "") n_czas = dajTekstDaty(dajPozycje(parseInt(w.n_poz), dane_poz).t);
        if (o_poz != "") o_czas = dajTekstDaty(dajPozycje(parseInt(w.o_poz), dane_poz).t);
        if (c_poz != "") c_czas = dajTekstDaty(dajPozycje(parseInt(w.c_poz), dane_poz).t);
        
        
        html = html + '<div class=\"wiadomosc\">\n';
            html = html + '<div id=\"wiad_' + w.id_wiad + '\" class=\"' + kierunek + '\">\n';
            
                html = html + '<div class=\"wiadom_tresc\">\n';
                    html = html + w.tresc + '\n';
                html = html + '</div>\n';
                
                html = html + '<div class=\"wiadom_info\">\n';
                
                    html = html + '<div class=\"wiadom_czasy\">\n';
                        html = html + '<h5 data-tx=\"przeczytana\"></h5>\n';
                        html = html + '<h4 class="wiad_czas_tx">' + c_czas + '</h4>\n';
                    html = html + '</div>\n';
                    
                    html = html + '<div class=\"wiadom_czasy\">\n';
                        html = html + '<h5 data-tx=\"odebrana\"></h5>\n';
                        html = html + '<h4 class="wiad_czas_tx">' + o_czas + '</h4>\n';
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



