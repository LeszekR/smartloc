//------------------------------------------------------------------------------
// ==> TU WSTAWIĆ POBRANIE WIADOMOŚCI JSON Z SERWERA
function DajWiadomosci(nr_zlecenia) {
    var wiadTest = {
        1600059: wiadomosci_1600059,
        1600078: wiadomosci_1600078,
        1600084: wiadomosci_1600084,
        1600118: wiadomosci_1600118,
        1600132: wiadomosci_1600132,
        1600158: wiadomosci_1600158,
        1600153: wiadomosci_1600153,
        1600160: wiadomosci_1600160,
        1600155: wiadomosci_1600155
    }
    return JSON.parse(wiadTest[nr_zlecenia]).wiadomosci;    
}

//------------------------------------------------------------------------------
// ==> TU WSTAWIĆ POBRANIE HISTORII POZYCJI JSON Z SERWERA
function DajHistoriePozycji(nr_zlecenia) {
    var pozTest = {
        1600059: pozycje_1600059,
        1600078: pozycje_1600078,
        1600084: pozycje_1600084,
        1600118: pozycje_1600118,
        1600132: pozycje_1600132,
        1600158: pozycje_1600158,
        1600153: pozycje_1600153,
        1600160: pozycje_1600160,
        1600155: pozycje_1600155
    }
    return JSON.parse(pozTest[nr_zlecenia]).pozycje;
}

//------------------------------------------------------------------------------
function tworzListeWiadomosci (nr_zlecenia) {

    dane_wiad = DajWiadomosci(nr_zlecenia);
    dane_poz = DajHistoriePozycji(nr_zlecenia);
    
    var txAutor = "napisał";
    var txNad = "wysłano";
    var txOdb = "odebrano";
    var txPrzecz = "przeczytano";
    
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
        
        if (n_poz != "") n_czas = DajTekstDaty(dane_poz[parseInt(w.n_poz)].t);
        if (o_poz != "") o_czas = DajTekstDaty(dane_poz[parseInt(w.o_poz)].t);
        if (c_poz != "") c_czas = DajTekstDaty(dane_poz[parseInt(w.c_poz)].t);
        
        
        html = html + '<div class=\"wiadomosc\">\n';
            html = html + '<div id=\"wiad_' + w.id_wiad + '\" class=\"' + kierunek + '\">\n';
            
                html = html + '<div class=\"wiadom_tresc\">\n';
                    html = html + w.tresc + '\n';
                html = html + '</div>\n';
                
                html = html + '<div class=\"wiadom_info\">\n';
                
                    html = html + '<div class=\"wiadom_czasy\">\n';
                        html = html + '<h5>' + txPrzecz + '</h5>\n';
                        html = html + '<h4 class="wiad_czas_tx">' + c_czas + '</h4 class="wiad_czas">\n';
                    html = html + '</div>\n';
                    
                    html = html + '<div class=\"wiadom_czasy\">\n';
                        html = html + '<h5>' + txOdb + '</h5>\n';
                        html = html + '<h4 class="wiad_czas_tx">' + o_czas + '</h4 class="wiad_czas">\n';
                    html = html + '</div>\n';
                    
                    html = html + '<div class=\"wiadom_czasy\">\n';
                        html = html + '<h5>' + txNad + '</h5>\n';
                        html = html + '<h4 class="wiad_czas_tx">' + n_czas + '</h4 class="wiad_czas">\n';
                    html = html + '</div>\n';
                    
                    html = html + '<div class=\"wiadom_autor\">\n';
                        html = html + '<h5>' + txAutor + '</h5>\n';
                        html = html + '<h4 class="wiad_autor_tx">' + autor + '</h4 class="wiad_czas">\n';
                    html = html + '</div>\n';
                    
                html = html + '</div>\n';
            html = html + '</div>\n';
        html = html + '</div>\n';
    }
    
    document.getElementById("wiadom_lista").innerHTML = html;
}



