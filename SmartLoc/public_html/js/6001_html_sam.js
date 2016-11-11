function smartloc_init() {
//    console.log("start init");
    dodajAkcje();
}

//------------------------------------------------------------------------------
function dodajAkcje() {
//    Array.from(document.getElementsByTagName("th")).forEach(
//            function() {console.log(this); this.addEventListener('click', sortuj);});

//    Array.from(document.getElementById("samoch_lista_tab_body").children).forEach(
//            function(){console.log(this); this.addEventListener('dblclick', pokazPrzebiegZlecenia);});

    Array.from(document.getElementsByTagName("th")).forEach(dodajSortowanie);
    dodajPokazPrzebiegZlec();
    document.getElementById("prz_wiad_samochody").addEventListener('click', pokazSamochody);
}

function dodajSortowanie(nag) {
    nag.addEventListener('click', sortuj);
}

function dodajPokazPrzebiegZlec() {
    Array.from(document.getElementById("samoch_lista_tab_body").children).forEach(dodajPokazPrzebieg);
}

function dodajPokazPrzebieg(wrsz) {
    wrsz.addEventListener('dblclick', pokazPrzebiegZlecenia);
}

//------------------------------------------------------------------------------
function tworzListeSamoch() {

    // czas bieżący w minutach
    //==> POPRAWIĆ po testach
    //    var teraz = (new Date()).getTime();
    var teraz = Date.parse("Sep 29, 2016, 8:00");
    //==<
    teraz = Math.round(teraz / 1000 / 60);

    var lista = "";
    for (i = 0; i < dane_sam.length; i++)
        lista = lista + tworzWiersz(i, teraz);

    document.getElementById("samoch_lista_tab_body").innerHTML = lista;

    ustawKolory(teraz);
}

//------------------------------------------------------------------------------
function tworzWiersz(i, teraz) {

    var wrsz = dane_sam[i];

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

    var wr = "<tr id=\"wiersz_" + i + "\">\n";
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
    wr = wr + "</tr>\n\n";
    return wr;
}

//------------------------------------------------------------------------------
function wstawTekst(id, i, tekst) {
    var pole = "";
//    pole = pole + "<td id=\"td_" + id + "_" + i + "\">";
    pole = pole + "<td name=\"td_" + id + "\">";
    pole = pole + tekst;
    pole = pole + "</td>\n";
    return pole;
}

//------------------------------------------------------------------------------
function wstawPoleKolor(id, i, tekst) {
    var pole = "";
    pole = pole + "<td  id=\"td_" + id + "_" + i + "\">";
    pole = pole + "<div id=\"" + id + "_" + i + "\">";
    pole = pole + tekst;
    pole = pole + "</div></td>\n";
    return pole;
}

//------------------------------------------------------------------------------
function wstawChkb(id, i) {
    var chk = "";
    chk = chk + "<td  id=\"td_" + id + "_" + i + "\">";
    chk = chk + "<div id=\"div_" + id + "_" + i + "\">";
    chk = chk + "<input id=\"" + id + "_" + i + "\" type=\"checkbox\"></input>";
    chk = chk + "</div></td>\n";
    return chk;
}

//------------------------------------------------------------------------------
function ustawKolory(teraz) {

    var kolor;

    var czasOdpytania;

    var wartosc;
    var check;
    var pole;


    for (var i = 0; i < dane_sam.length; i++) {

        // sygnalizacja, że dawno nie odpytano pozycji
        pole = document.getElementById("ost_odpyt_" + i);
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
        pole = document.getElementById("nowa_wiadom_" + i);

        if (dane_sam[i]["nowa_wiadom"] == 'true') {
            pole.classList.add("tloZielone");
        } else {
            pole.classList.remove("tloZielone");
        }


        // ostrzeżenie przed możliwym spóźnieniem
        pole = document.getElementById("czas_dojazdu_" + i);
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
        pole = document.getElementById("tel_aktywny_" + i);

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
