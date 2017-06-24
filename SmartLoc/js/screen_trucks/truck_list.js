
//------------------------------------------------------------------------------
function initMainList() {
    listaBody = newNode("tbody", ["id", "samoch_lista_body"], ["class", "lista_body"]);

    var lista = document.getElementById("samoch_lista");
    lista.innerHTML = "";
    lista.appendChild(listaBody);

    makeMainList(false);
    refreshSorting();
    stopTimer();
    timer = setInterval(refreshMainList, refreshInterval);
}

//------------------------------------------------------------------------------
function refreshMainListGui() {
    wczytaj(function () {
        makeMainList(true);
    });
}

//------------------------------------------------------------------------------
function refreshMainList() {
    makeMainList(true);
}

//------------------------------------------------------------------------------
function makeMainList(refresh) {
    var old_dane_sam = [];
    var i = dane_sam.length;
    while (i--)
        old_dane_sam[i] = dane_sam[i]

    dajSamochody(refresh);

    mergeArrays(old_dane_sam, dane_sam,
            'nr_zlec_naszego,sam_nr_rej',
            newCar, carDeleted, carModified,
            true, {refresh: refresh});

    refreshTrucksList();

//    // nadanie nowych identyfikatorów wierszom po usunięciu niektórych
//    if (!isDeltaEmpty())
//        for (var i = 0; i < dane_sam.length; i++) {
//            dajElemPoId(dane_sam[i]["wiersz"]).id = 'wiersz_' + i;
//            dane_sam[i]["wiersz"] = 'wiersz_' + i;
//        }

    if (refresh) {
        refreshSorting();
        refreshFiltering();
    }
}

//------------------------------------------------------------------------------
function newCar(carData, index, additionalEventArgs) {
    var wiersz = carData["wiersz"];
    if (wiersz == undefined) {
        wiersz = newNode("tr", ["id", "wiersz_" + index]);
        $(wiersz).data("dane_samochodu", carData);
        $(wiersz).data("newRow", true);
        carData["wiersz"] = wiersz;
        carData["wybierz"] = false;

        $("#samoch_lista_body").append(wiersz);
    }

    if (additionalEventArgs.refresh) {
        addCarOntoMap(carData);
    }
}

//------------------------------------------------------------------------------
function carDeleted(carData, index, additionalEventArgs) {
    $(carData.wiersz).remove();
    deleteCarFromMap(carData);
}

//------------------------------------------------------------------------------
function carModified(oldData, oldIndex, newData, newIndex, modifiedFields, additionalEventArgs) {
    if (newData.ost_poz_y != oldData.ost_poz_y || newData.ost_poz_y != oldData.ost_poz_y)
        refreshCarOnMap(newData);
}

//------------------------------------------------------------------------------
function refreshTrucksList() {
    // czas bieżący w minutach
    //==> POPRAWIĆ po testach
    //    var teraz = Date.parse("Sep 29, 2016, 8:00");
    //==<
    var teraz = (new Date()).getTime();
    teraz = Math.round(teraz / 1000 / 60);

    for (i = 0; i < dane_sam.length; i++)
        refreshTruckData(i, teraz);

    // JS nie zarejestruje tego samego listenera drugi raz - nie trzeba się tym martwić
    addActions("listaSamochodow");

    ustawKolory(teraz);
    showTruckMap();
}

//------------------------------------------------------------------------------
function refreshTruckData(i, teraz) {

//    var grupa_id = dajCookie('grupa_id');
    var dane = dane_sam[i];

    // czas odpytania ostatniej pozycji
    // zakładam, ze czas pozycji będzie rejestrowany w bazie w sekundach
    var czasOdpyt = dane["ost_odpyt"];
    if (czasOdpyt != '')
        czasOdpyt = dajCzasTxt((teraz * 60 - parseInt(czasOdpyt)), 'ms');

//    // szacowany przez Google czas dojazdu do miejsca zał lub rozł (zależnie od statusu)
//    // zakładam, że czas zostanie pobrany z Google Maps w minutach
//    var czasDojazdu = czasDojazduNastMiejsce(dane, false); // TODO: do wywalenia (serwer ma to liczyć)
//    czasDojazdu = dajCzasTxt(czasDojazdu, 'm');
//
    // zapisanie ustawionego czasu dojazdu dla potrzeb późniejszego filtrowania
//    dane_sam[i]["czas_dojazdu"] = czasDojazdu;

    htmlWierszSamochod(dane, czasOdpyt);
}

//------------------------------------------------------------------------------
function wstawTekst(wrsz, newRow, id, tekst) {
    if (tekst.indexOf("(0)") > -1)
        tekst = '';
    tekst = tekst.replace('undefined', '');
    if (newRow) {
        var pole = "";
        pole += "<td class=\"" + id + "\">";
        pole += "</td>\n";

        $(wrsz).append(pole);
    }
    $("." + id, $(wrsz)).html(tekst);
}

//------------------------------------------------------------------------------
function wstawPoleKolor(wrsz, newRow, id, tekst) {
    if (newRow) {
        var pole = "";
        pole += "<td  class=\"td_" + id + "\">";
        pole += "<div class=\"div_" + id + "\">";
        pole += "</div></td>\n";

        $(wrsz).append(pole);
    }
    $(".div_" + id, $(wrsz)).html(tekst);
}

//------------------------------------------------------------------------------
function wstawChkb(wrsz, newRow, id) {
    if (newRow) {
        var chk = "";
        chk += "<td  class=\"td_" + id + "\">";
        chk += "<div class=\"div_" + id + "\">";
        chk += "<input class=\"" + id + "\" type=\"checkbox\"></input>";
        chk += "</div></td>\n";

        $(wrsz).append(chk);
    }
}

//------------------------------------------------------------------------------
function ustawKolory(teraz) {

    var wiersz, pole, czasOdpytania;

    for (var i = 0; i < dane_sam.length; i++) {

        wiersz = dajElemPoId("wiersz_" + i);

        // sygnalizacja, że dawno nie odpytano pozycji
        pole = dajDzieckoPoKlasie(wiersz, ["td_ost_odpyt", "div_ost_odpyt"]);
        czasOdpytania = dane_sam[i]["ost_odpyt"];

        if (czasOdpytania == '') {
            pole.classList.remove("ostrzezenie");
            pole.classList.add("alarm");
        } else if (czasOdpytania < teraz - godz_od_odpyt_czerwony - min_od_odpyt_czerwony) {
            pole.classList.remove("ostrzezenie");
            pole.classList.add("alarm");
        } else if (czasOdpytania < teraz - godz_od_odpyt_zolty - min_od_odpyt_zolty) {
            pole.classList.add("ostrzezenie");
            pole.classList.remove("alarm");
        } else {
            pole.classList.remove("ostrzezenie");
            pole.classList.remove("alarm");
        }

        // informacja o nie odczytanej wiadomości
        pole = dajDzieckoPoKlasie(wiersz, ["td_nowa_wiadom", "div_nowa_wiadom"]);

        if (dane_sam[i]["nowa_wiadom"] == "1")
            pole.classList.add("jestOk");
        else
            pole.classList.remove("jestOk");


        // ostrzeżenie przed możliwym spóźnieniem
        pole = dajDzieckoPoKlasie(wiersz, ["td_czas_dojazdu", "div_czas_dojazdu"]);
        alarm = alarmSpoznienia(dane_sam[i], teraz);

        if (alarm == 2) {
            pole.classList.remove("ostrzezenie");
            pole.classList.add("alarm");
        } else if (alarm == 1) {
            pole.classList.add("ostrzezenie");
            pole.classList.remove("alarm");
        } else {
            pole.classList.remove("ostrzezenie");
            pole.classList.remove("alarm");
        }

        // ostrzeżenie, że kierowca ma wyłączoną aplikację na smartfonie
        pole = dajDzieckoPoKlasie(wiersz, ["td_tel_aktywny", "div_tel_aktywny"]);
        var akt = dane_sam[i]["tel_aktywny"];

        if (akt == 'aktywny') {
            pole.classList.add("jestOk");
            pole.classList.remove("alarm");
        } else {
            pole.classList.add("alarm");
            pole.classList.remove("jestOk");
        }
    }
}

//------------------------------------------------------------------------------
function alarmSpoznienia(wrsz, teraz) {

    var czasy = czasDojazduNastMiejsce(wrsz, true);
    var termin = czasy[0];
    var czasDojazdu = czasy[1];

    if (czasDojazdu === undefined)
        return 2;
    else if (teraz + czasDojazdu + czas_dojazdu_czerwony > termin)
        return 2;
    else if (teraz + czasDojazdu + czas_dojazdu_zolty > termin)
        return 1;
    else
        return 0;
}

//------------------------------------------------------------------------------
// szacowany przez Google czas dojazdu do miejsca zał lub rozł (zależnie od statusu)
// zakładam, że czas zostanie pobrany z Google Maps w minutach
function czasDojazduNastMiejsce(wrsz, terminOrazCzas) {

    var status = wrsz["status"];

    var termin, czasDojazdu;

    // ==> ZMIENIĆ: z danych próbnych w JSON na faktyczne przeliczanie z Google Maps
    // ==> pobierać następne miejsce załadunku / rozładunku i liczyć czas do niego
    if (status == "p") {
        termin = wrsz["zalad_termin"];
        czasDojazdu = 1000;
    } else if (status == "z") {
        wartosc = wrsz["rozlad_termin"];
//        czasDojazdu = wrsz["czas_do_rozl"];
        czasDojazdu = 2000;
    }

    if (terminOrazCzas)
        return [termin, czasDojazdu];
    else
        return czasDojazdu;
}

//------------------------------------------------------------------------------
// pobiera czas w minutach - zwraca string ""gg:mm"
function dajCzasTxt(czas, jednostka) {

    if (czas === undefined || czas === '')
        return '';

    else {

        switch (jednostka) {
            case 's':
                czas = czas / 60 | 0;
                break;

            case 'ms':
                czas = czas / 60000 | 0;
                break;
        }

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
}
