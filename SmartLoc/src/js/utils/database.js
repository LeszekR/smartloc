//------------------------------------------------------------------------------
// ewentualne ARGUMENTY do zapytania http trzeba podać jako gotowy STRING 
// w postaci "zmienna=wartosc&zmienna=wartosc&..."
// 
// ewentualne NAGŁOWKI do zapytania http trzeba podać jako dodatkowe argumenty 
// tej funkcji w postaci "naglowek=tresc" i oddzielić kolejnymi przecinkami
//
// Na podstawie hash'a danych stwierdzi, czy zaszly zmiany i nie wywola funkcji jezeli hash bedzie rowny staremu hashowi


var dataHashes = {};




// TABLICE ODŚWIEŻANE CYKLICZNIE
//==============================================================================
function dajSamochody() {
    ajaxGetNewOnly(ustawSamochody, '/php/data_get/daj_samoch_zlec.php', false);
}
function ustawSamochody(json) {
    if (!sprawdzBlad(json))
        return;
    var newTruckDataArr = JSON.parse(json).samochody;
    truckDataArr = newTruckDataArr;
    truckDataAllScreens['currentOrders'] = newTruckDataArr;
}

//------------------------------------------------------------------------------
function getOrders() {
    ajaxGetNewOnly(readOrders, '/php/data_get/daj_zlecenia.php', false);
}
function readOrders(json) {
    if (!sprawdzBlad(json))
        return;
    ordUnassignData = [];
    ordUnassignData = JSON.parse(json).zlecenia;
}

//------------------------------------------------------------------------------
function dajTrase() {
    ajaxGetNewOnly(ustawTrase, '/php/data_get/daj_trase.php', false, 'zlecenie=' + currentOrderId);
}
function ustawTrase(json) {
    if (!sprawdzBlad(json))
        return;
    routeData = [];
    routeData = JSON.parse(json).trasa;
}


// FORM ZLECENIA ZAMKNIĘTE
//==============================================================================
function dajComboZlecZamkn() {
    ajaxGet(ustawComboZlecZamkn, '/php/data_get/daj_combo_zlec_zamkn.php', false, '');
}
function ustawComboZlecZamkn(json) {
    if (!sprawdzBlad(json))
        return;
    daneKlienci = JSON.parse(json).comboZlecZamkn.klient;
    danePrzewozn = JSON.parse(json).comboZlecZamkn.przewoznik;
    daneKierowcy = JSON.parse(json).comboZlecZamkn.kierowca;
    daneSamoch = JSON.parse(json).comboZlecZamkn.sam_nr_rej;
    daneNaczepy = JSON.parse(json).comboZlecZamkn.nacz_nr_rej;
    daneSpedyt = JSON.parse(json).comboZlecZamkn.spedytorzy;
}
//------------------------------------------------------------------------------
function dajZlecZamkn() {
    var args =
            ($('#zlec_zamkn_nr_nasz').val() === '' ? '' : 'nr_nasz=' + $('#zlec_zamkn_nr_nasz').val() + '&') +
            ($('#zlec_zamkn_nr_klienta').val() === '' ? '' : 'nr_klienta=' + $('#zlec_zamkn_nr_klienta').val() + '&') +
            ($('#zlec_zamkn_od').val() === '' ? '' : 'od=' + $('#zlec_zamkn_od').val() + '&') +
            ($('#zlec_zamkn_do').val() === '' ? '' : 'do=' + $('#zlec_zamkn_do').val() + '&') +
            ($('#zlec_zamkn_klient').val() === '' ? '' : 'klient=' + $('#zlec_zamkn_klient').val() + '&') +
            ($('#zlec_zamkn_przewoznik').val() === '' ? '' : 'przewoznik=' + $('#zlec_zamkn_przewoznik').val() + '&') +
            ($('#zlec_zamkn_samochod').val() === '' ? '' : 'samochod=' + $('#zlec_zamkn_samochod').val() + '&') +
            ($('#zlec_zamkn_naczepa').val() === '' ? '' : 'naczepa=' + $('#zlec_zamkn_naczepa').val() + '&') +
            ($('#zlec_zamkn_kierowca').val() === '' ? '' : 'kierowca=' + $('#zlec_zamkn_kierowca').val() + '&') +
            ($('#zlec_zamkn_spedytor').val() === '' ? '' : 'spedytor=' + $('#zlec_zamkn_spedytor').val())
            ;
    ajaxGetNewOnly(ustawZlecZamkn, '../php/data_get/daj_samoch_zlec.php', false, args);
}
function ustawZlecZamkn(json) {
    if (!sprawdzBlad(json))
        return;
    truckDataAllScreens['closedOrders'] = [];
    truckDataAllScreens['closedOrders'] = JSON.parse(json).samochody;
    truckDataArr = truckDataAllScreens['closedOrders'];
}



// DANE POBIERANE JEDNORAZOWO
//==============================================================================
function dajZlecenieWyslane(wiadomosc_id) {
    ajaxGet(ustawZlecWyslane, '/php/data_get/daj_zlec_wyslane.php', false, 'wiadomosc_id=' + wiadomosc_id);
}
function ustawZlecWyslane(json) {
    if (!sprawdzBlad(json))
        return;
    dane_zlec_wysl = JSON.parse(json).zlecenie;
}
//------------------------------------------------------------------------------
function dajAdresyPelne(nrZlecenia) {
    ajaxGet(ustawAdresyPelne, '/php/data_get/daj_adresy.php', false, 'zlecenie=' + nrZlecenia + '&pelne=true');
}
function ustawAdresyPelne(json) {
    if (!sprawdzBlad(json))
        return;
    dan_adr_pelne = JSON.parse(json).adresy;
}


// COLORS
// =============================================================================
function getColorThemes() {
    ajaxGet(setColorThemes, '/php/colors/get_color_themes.php', false);
}
function setColorThemes(json) {
    if (!sprawdzBlad(json))
        return;
    let colorThemesObj = JSON.parse(json).colorThemes;
    makeThemesTable(colorThemesObj);
}
//------------------------------------------------------------------------------
function getColorArrAndTemplate(themeId) {
    let themeGet = themeId ? 'kolor=' + themeId : '';
    ajaxGet(setColorArrAndTemplate, '/../../php/colors/get_color_arr_templ.php', false, themeGet);
}
function setColorArrAndTemplate(json) {
    if (!sprawdzBlad(json))
        return;
    let colorArrTempl = JSON.parse(json).colorArrayAndTemplate;
    cssPlaceholdGlobObj = colorArrTempl.colorArray;
    cssLinkTemplate = colorArrTempl.colorCssTemplate;
    let themeId = colorArrTempl.themeId;
    if (themeId !== kolorGUI) {
        changeGlobalCss();
        kolorGUI = themeId;
    }
}
//------------------------------------------------------------------------------
function saveColorTheme(name, themeObj, themeId) {
    let nameArg, themeObjArg, themeIdArg = '';
    nameArg = 'name=' + name;
    themeObjArg = '&themeObj=' + JSON.stringify(themeObj);
    if (themeId)
        themeIdArg = '&id=' + themeId;
    ajaxPost(setColorThemes, '/php/colors/db_theme_save.php', true, nameArg + themeObjArg + themeIdArg, );
}
//------------------------------------------------------------------------------
function deleteColorTheme(name, id) {
    ajaxPost(setColorThemes, '/php/colors/db_theme_del.php', true, 'id=' + id + '&name=' + name);
}


// FORM NOWY UŻYTKOWNIK
//==============================================================================
function dajGrupy() {
    ajaxGet(ustawGrupy, '/php/data_get/daj_grupy.php', false, '');
}
function ustawGrupy(json) {
    if (!sprawdzBlad(json))
        return;
    daneGrupy = JSON.parse(json).grupy;
}
//------------------------------------------------------------------------------
function dajKontrahentow() {
    ajaxGet(ustawKontrah, '/php/data_get/daj_kontrahentow.php', false, '');
}
function ustawKontrah(json) {
    if (!sprawdzBlad(json))
        return;
    daneKontrah = JSON.parse(json).kontrahenci;
}
//------------------------------------------------------------------------------
function zapiszUzytk() {
    var form = $('#form_nowy_uzytk');
    $.ajax({
        method: 'POST',
        url: '../php/data_record/record_user.php',
        async: false,
        data: {
            log_login: $(form).find('#log_login').val(),
            log_haslo: $(form).find('#log_haslo').val(),
            imie: $(form).find('#imie').val(),
            nazwisko: $(form).find('#nazwisko').val(),
            firma_id: $(form).find('#firma').val(),
            login: $(form).find('#login').val(),
            haslo: $(form).find('#haslo').val(),
            mail: $(form).find('#mail').val(),
            grupa_id: $(form).find('#grupa').val()
        },
        success: ukryjDodajUzytkownika,
        error: httpErrorShow
    });
}


// OKNO ZMIANA STATUSU ADRESU ZLECENIA
//==============================================================================
function updStatusAddr() {
    $.ajax({
        method: 'POST',
        url: '../php/data_record/upd_addr_status.php',
        async: false,
        data: {
            addrId: addrId,
            status: !addrDone
        },
        success: onAddrStatusChanged,
        error: httpErrorShow
    });
}
//------------------------------------------------------------------------------
function updStatusOrd() {
    $.ajax({
        method: 'POST',
        url: '../php/data_record/upd_addr_status.php',
        async: false,
        data: {
            ordNo: currentOrderId,
            status: true
        },
//        success: makeTruckList,
        error: httpErrorShow
    });
}


// INNE
//==============================================================================
function dajSlownik(jezyk) {
    if (jezyk === undefined)
        ajaxGet(ustawSlownik, './php/data_get/daj_slownik.php', false);
    else
        ajaxGet(ustawSlownik, './php/data_get/daj_slownik.php', true, 'jezyk=' + jezyk);
}
function ustawSlownik(json) {
    if (!sprawdzBlad(json))
        return;
    slownik = JSON.parse(json);
    wstawOpisy();
}
//------------------------------------------------------------------------------
function sprawdzBlad(json) {
    if (json.substring(0, 20).replace(/\s+/g, '').indexOf("{") != 0) {
        dialog(json);
        return false;
    }
    return true;
}
//------------------------------------------------------------------------------
function wynikZapytBazy(tekst) {
    if (tekst !== null)
        dialog(tekst);
}
//------------------------------------------------------------------------------
function dbMarkMessageAsRead(message) {
    $.post('../php/msg_office/office_read_confirm.php',
            {
                id: message.id_wiad
            },
            wynikZapytBazy);
}
//------------------------------------------------------------------------------
function postSendTrpOrder(data) {
    $.ajax(
            {
                type: 'POST',
                url: '../php/msg_office/send_trp_order.php',
                data: data,
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy
            });
}



//function ajaxPost(funkcja, url, asynch, argumenty, naglowki) {
//        if (typeof (argumenty) == 'undefined' || argumenty === null) {
//        argumenty = '';
//    }
//    var xhttp = new XMLHttpRequest();
//    xhttp.onreadystatechange = function () {
//        if (this.readyState == 4 && this.status == 200)
//            funkcja(this.responseText);
//    };
//    xhttp.open("POST", url, asynch);
//    dodajNaglowki(xhttp, naglowki);
//    arg = argumenty.split('&');
//    var dane = {};
//    for (var i = 0; i < arg.length; i++) {
//        a = arg[i].split('=');
//        dane[a[0]] = a[1];
//    }
//    xhttp.send(argumenty);
//}


// NARZĘDZIA
//==============================================================================
function ajaxGet(funkcja, url, asynch, argumenty, naglowki) {
    if (typeof (argumenty) == 'undefined' || argumenty === null) {
        argumenty = '';
    }

    if (argumenty != '')
        url += "?" + argumenty;
    var xhttp = new XMLHttpRequest();
    xhttp.open("GET", url, asynch);
    dodajNaglowki(xhttp, naglowki);
    xhttp.onreadystatechange = function () {
        if (this.readyState == 4 && this.status == 200)
            funkcja(this.responseText);
    };
    xhttp.send();
}
//------------------------------------------------------------------------------
function ajaxGetNewOnly(funkcja, url, asynch, argumenty) {
    (function (callback, url) {
        var newOnlyCallback = function (data) {
            if (data == null || data == '')
                return;
            var newHash = md5(data);
            if (oldHash == newHash)
                return;
            dataHashes[url] = newHash;
            callback(data);
        }

        var oldHash = dataHashes[url];
        if (oldHash !== undefined) {
//            if (typeof (argumenty) == 'undefined' || argumenty === null || argumenty === '')
//                argumenty = '';
//            else
//                argumenty += "&";
            let noArgs = typeof (argumenty) == 'undefined' || argumenty === null || argumenty === '';
            argumenty += (noArgs ? '' : "&") + "previousDataHash=" + oldHash;
        }

        ajaxGet(newOnlyCallback, url, asynch, argumenty);
    })(funkcja, url);
}
//------------------------------------------------------------------------------
function ajaxPost(successCallback, url, asynch, argumenty, naglowki) {

    arg = argumenty.split('&');
    var daneWyslij = new FormData();
    for (var i = 0; i < arg.length; i++) {
        a = arg[i].split('=');
        daneWyslij.append(a[0], a[1]);
    }

//    addHeaders = function (xhrObj, naglowki) {
//            xhrObj.setRequestHeader("Content-Type", "application/json");
//            xhrObj.setRequestHeader("Accept", "application/json");
//        }

// wysłanie do serwera
    $.ajax({
        type: 'POST',
        url: url,
        data: daneWyslij,
        cache: false,
        contentType: false,
        processData: false,
        async: asynch,
        success: successCallback,
        error: httpErrorShow
    });
}
//------------------------------------------------------------------------------
function dodajNaglowki(xhttp, naglowki) {
    if (naglowki !== undefined && naglowki !== null)
        if (naglowki.length > 5) {
            var i = 5, naglowek;
            do {
                naglowek = naglowki[i].split('=');
                xhttp.setRequestHeader(naglowek[0], naglowek[1]);
                i++;
            }
            while (i < naglowki.length)
        }
}
