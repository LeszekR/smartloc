//------------------------------------------------------------------------------
function tworzListeSamoch() {

    // czas bieżący w minutach
    //==> POPRAWIĆ po testach
    //    var teraz = (new Date()).getTime();
    var teraz = Date.parse("Sep 29, 2016, 8:00");
    //==<
    teraz = Math.round(teraz / 1000 / 60);

    var listaBody = nowyWezel("tbody", ["id", "samoch_lista_body"]);
    
//    var lista = "";
    for (i = 0; i < dane_sam.length; i++)
//        lista = lista + tworzWiersz(i, teraz);
        listaBody.appendChild(tworzWiersz(i, teraz));

//    document.getElementById("samoch_lista_body").innerHTML = lista;
    document.getElementById("samoch_lista").innerHTML = "";
    document.getElementById("samoch_lista").appendChild(listaBody);

    ustawKolory(teraz);
    pokazMapeSamochodow();
}

//------------------------------------------------------------------------------
function tworzWiersz(i, teraz) {

    var wrsz = dane_sam[i];
    
//    var widoczny = "pokaz";
//    if (!pokazWiersz(dane_sam, i))
//        widoczny = "ukryj";

    // czas odpytania ostatniej pozycji
    // zakładam, ze czas odpytania będzie rejestrowany w bazie w minutach
    var czasOdpyt = dajCzasTxt((teraz - parseInt(wrsz["ost_odpyt"])));

    // szacowany przez Google czas dojazdu do miejsca zał lub rozł (zależnie od statusu)
    // zakładam, że czas zostanie pobrany z Google Maps w minutach
    var status = wrsz["status"];
    var czasDojazdu = "";
    if (status != "r") {
        if (status == "p")
            czasDojazdu = wrsz["czas_do_zal"];
        else if (status == "z")
            czasDojazdu = wrsz["czas_do_rozl"];
        czasDojazdu = dajCzasTxt(czasDojazdu);
    }
    
    // zapisanie ustawionego czasu dojazdu dla potrzeb późniejszego filtrowania
    dane_sam[i]["czas_dojazdu"] = czasDojazdu;

//    var wr = "<tr id=\"wiersz_" + i + "\" class=\"" + widoczny + "\">\n";
    var wr = ""
    wr = wr + wstawChkb("wybierz", i);
    wr = wr + wstawPoleKolor("ost_odpyt", i, czasOdpyt);
    wr = wr + wstawTekst("nr_zlec_naszego", i, wrsz["nr_zlec_naszego"]);
    wr = wr + wstawTekst("klient", i, wrsz["klient"]);
    wr = wr + wstawTekst("nr_zlec_klienta", i, wrsz["nr_zlec_klienta"]);
    wr = wr + wstawTekst("przewoznik", i, wrsz["przewoznik"]);
    wr = wr + wstawTekst("kierowca", i, wrsz["kierowca"]);
    wr = wr + wstawTekst("sam_nr_rej", i, wrsz["sam_nr_rej"] + " " + wrsz["nacz_nr_rej"]);
    wr = wr + wstawTekst("status", i, wrsz["status"]);
    wr = wr + wstawPoleKolor("czas_dojazdu", i, czasDojazdu);
    wr = wr + wstawTekst("spedytorzy", i, wrsz["spedytorzy"]);
    wr = wr + wstawPoleKolor("nowa_wiadom", i, "");
    wr = wr + wstawPoleKolor("tel_aktywny", i, "");
//    wr = wr + "</tr>\n\n";

//    return wr;
    var nowyWiersz = nowyWezel("tr", ["id", "wiersz_" + i], ["class", "pokaz"]);
    nowyWiersz.innerHTML = wr;
    dane_sam[i]["wiersz"] = nowyWiersz;
    
    return nowyWiersz;
}

//------------------------------------------------------------------------------
function wstawTekst(id, i, tekst) {
    var pole = "";
    pole = pole + "<td id=\"" + id + "\">";
    pole = pole + tekst;
    pole = pole + "</td>\n";
    return pole;
}

//------------------------------------------------------------------------------
function wstawPoleKolor(id, i, tekst) {
    var pole = "";
    pole = pole + "<td  id=\"td_" + id + "\">";
    pole = pole + "<div id=\"" + id + "\">";
    pole = pole + tekst;
    pole = pole + "</div></td>\n";
    return pole;
}

//------------------------------------------------------------------------------
function wstawChkb(id, i) {
    var chk = "";
    chk = chk + "<td  id=\"td_" + id + "\">";
    chk = chk + "<div id=\"div_" + id + "\">";
    chk = chk + "<input id=\"" + id + "\" type=\"checkbox\"></input>";
    chk = chk + "</div></td>\n";
    return chk;
}

//------------------------------------------------------------------------------
function ustawKolory(teraz) {

    var wiersz, pole, czasOdpytania;

    for (var i = 0; i < dane_sam.length; i++) {

        wiersz = dajElemPoId("wiersz_" + i);
        
        // sygnalizacja, że dawno nie odpytano pozycji
        pole = dajDzieckoPoId(wiersz, "td_ost_odpyt", "ost_odpyt");
        czasOdpytania = parseInt(dane_sam[i]["ost_odpyt"]);

        if (czasOdpytania < teraz - godz_od_odpyt_czerwony - min_od_odpyt_czerwony) {
            pole.classList.remove("tloZolte");
            pole.classList.add("tloCzerwone");
        } else if (czasOdpytania < teraz - godz_od_odpyt_zolty - min_od_odpyt_zolty) {
            pole.classList.add("tloZolte");
            pole.classList.remove("tloCzerwone");
        } else {
            pole.classList.remove("tloZolte");
            pole.classList.remove("tloCzerwone");
        }

        // informacja o nie odczytanej wiadomości
        pole = dajDzieckoPoId(wiersz, "td_nowa_wiadom", "nowa_wiadom");

        if (dane_sam[i]["nowa_wiadom"] == "1")
            pole.classList.add("tloZielone");
        else
            pole.classList.remove("tloZielone");
        

        // ostrzeżenie przed możliwym spóźnieniem
        pole = dajDzieckoPoId(wiersz, "td_czas_dojazdu", "czas_dojazdu");
        alarm = alarmSpoznienia(dane_sam[i], teraz);

        if (alarm == 2) {
            pole.classList.remove("tloZolte");
            pole.classList.add("tloCzerwone");
        } else if (alarm == 1) {
            pole.classList.add("tloZolte");
            pole.classList.remove("tloCzerwone");
        } else {
            pole.classList.remove("tloZolte");
            pole.classList.remove("tloCzerwone");
        }

        // ostrzeżenie, że kierowca ma wyłączoną aplikację na smartfonie
        pole = dajDzieckoPoId(wiersz, "td_tel_aktywny", "tel_aktywny");

        if (dane_sam[i]["tel_aktywny"] == 'true') {
            pole.classList.add("tloZielone");
            pole.classList.remove("tloCzerwone");
        } else {
            pole.classList.add("tloCzerwone");
            pole.classList.remove("tloZielone");
        }
    }
}

//------------------------------------------------------------------------------
function alarmSpoznienia(wrsz, teraz) {

    var status;
    var czasDojazdu;
    var termin;

    status = wrsz["status"];

    if (status == "p") {
        termin = wrsz["zalad_termin"];
        czasDojazdu = wrsz["czas_do_zal"];
    } else if (status == "z") {
        wartosc = wrsz["rozlad_termin"];
        czasDojazdu = wrsz["czas_do_rozl"];
    }

    if (teraz + czasDojazdu + czas_dojazdu_czerwony > termin)
        return 2;
    else if (teraz + czasDojazdu + czas_dojazdu_zolty > termin)
        return 1;
    else
        return 0;
}


//------------------------------------------------------------------------------
// pobiera czas w minutach - zwraca string ""gg:mm"
function dajCzasTxt(czas) {

    var czasMin = czas % 60;
    var czasGodz = (czas - czasMin) / 60;

    czasGodz = czasGodz.toString();
    czasMin = czasMin.toString();

    if (czasGodz.length < 2)
        czasGodz = "0" + czasGodz;

    if (czasMin.length < 2)
        czasMin = "0" + czasMin;

    return czasGodz + ":" + czasMin;
}
