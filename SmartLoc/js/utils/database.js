//------------------------------------------------------------------------------
// ewentualne ARGUMENTY do zapytania http trzeba podać jako gotowy STRING 
// w postaci "zmienna=wartosc&zmienna=wartosc&..."
// 
// ewentualne NAGŁOWKI do zapytania http trzeba podać jako dodatkowe argumenty 
// tej funkcji w postaci "naglowek=tresc" i oddzielić kolejnymi przecinkami
//
// Na podstawie hash'a danych stwierdzi, czy zaszly zmiany i nie wywola funkcji jezeli hash bedzie rowny staremu hashowi

var dataHashes = {};


////------------------------------------------------------------------------------
//function ajaxGetFlex(refresh, funkcja, url, asynch, argumenty) {
//    var dataSource = ajaxGetNewOnly;
////    if (!refresh)
////        dataSource = ajaxGet;
//    dataSource(funkcja, url, asynch, argumenty);
//}

//------------------------------------------------------------------------------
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
            if (data == null || data == '') {
                return;
            }
            var newHash = md5(data);
            if (oldHash == newHash) {
                return;
            }
            dataHashes[url] = newHash;
            callback(data);
//			funkcja(data);
        }

        var oldHash = dataHashes[url];
        if (oldHash !== undefined) {
            if (typeof (argumenty) == 'undefined' || argumenty === null) {
                argumenty = '';
            }
            else if (argumenty != '') {
                argumenty += "&";
            }
            argumenty += "previousDataHash=" + oldHash;
        }

        ajaxGet(newOnlyCallback, url, asynch, argumenty);
    })(funkcja, url);
}

//------------------------------------------------------------------------------
function ajaxPost(funkcja, url, asynch, argumenty, naglowki) {

//    if (typeof (argumenty) == 'undefined' || argumenty === null) {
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

    arg = argumenty.split('&');
    var daneWyslij = new FormData();
    for (var i = 0; i < arg.length; i++) {
        a = arg[i].split('=');
        daneWyslij.append(a[0], a[1]);
    }

    // wysłanie do serwera
    $.ajax(
            {
                type: 'POST',
                url: url,
                data: daneWyslij,
                cache: false,
                contentType: false,
                processData: false,
                async: asynch,
                success: funkcja,
                error: wynikZapytBazy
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

//------------------------------------------------------------------------------
function dajSlownik(jezyk) {
    if (jezyk == undefined)
        ajaxGet(ustawSlownik, './php/get_data/daj_slownik.php', false);
    else
        ajaxGet(ustawSlownik, './php/get_data/daj_slownik.php', true, 'jezyk=' + jezyk);
}
function ustawSlownik(json) {
    json = sprawdzBlad(json);
    slownik = JSON.parse(json);
    wstawOpisy();
}


// TABLICE ODŚWIEŻANE CYKLICZNIE
//==============================================================================
function dajSamochody() {
//function dajSamochody(refresh) {
    ajaxGetNewOnly(ustawSamochody, '/php/get_data/daj_samoch_zlec.php', false);
//    ajaxGetFlex(refresh, ustawSamochody, '/php/get_data/daj_samoch_zlec.php', false);
}
function ustawSamochody(json) {
    json = sprawdzBlad(json);
    dane_zlecen['currentOrders'] = [];
    dane_zlecen['currentOrders'] = JSON.parse(json).samochody;
}

//------------------------------------------------------------------------------
function getOrders(refresh) {
    ajaxGetNewOnly(readOrders, '/php/get_data/daj_zlecenia.php', false);
//    ajaxGetFlex(refresh, readOrders, '/php/get_data/daj_zlecenia.php', false);
}
function readOrders(json) {
    json = sprawdzBlad(json);
    dane_zlec = [];
    dane_zlec = JSON.parse(json).zlecenia;
}

//------------------------------------------------------------------------------
function dajWiadomosci(nrZlecenia, refresh) {
    ajaxGetNewOnly(ustawWiadomosci, '/php/get_data/daj_wiadomosci.php', false, 'zlecenie=' + nrZlecenia);
//    ajaxGetFlex(refresh, ustawWiadomosci, '/php/get_data/daj_wiadomosci.php', false, 'zlecenie=' + nrZlecenia);
}
function ustawWiadomosci(json) {
    json = sprawdzBlad(json);
    dane_wiad = [];
    dane_wiad = JSON.parse(json).wiadomosci;
}

//------------------------------------------------------------------------------
function dajPozycjeAll(nrZlecenia, refresh) {
    ajaxGetNewOnly(ustawPozycjeAll, '/php/get_data/daj_pozycje.php', false, 'zlecenie=' + nrZlecenia);
//    ajaxGetFlex(refresh, ustawPozycjeAll, '/php/get_data/daj_pozycje.php', false, 'zlecenie=' + nrZlecenia);
}
function ustawPozycjeAll(json) {
    json = sprawdzBlad(json);
    dane_poz = [];
    dane_poz = JSON.parse(json).pozycje;
}

//------------------------------------------------------------------------------
function dajAdresy(nrZlecenia, refresh) {
    ajaxGetNewOnly(ustawAdresy, '/php/get_data/daj_adresy.php', false, 'zlecenie=' + nrZlecenia);
//    ajaxGetFlex(refresh, ustawAdresy, '/php/get_data/daj_adresy.php', false, 'zlecenie=' + nrZlecenia);
}
function ustawAdresy(json) {
    json = sprawdzBlad(json);
    dane_adr = [];
    dane_adr = JSON.parse(json).adresy;
}



// DANE POBIERANE JEDNORAZOWO
//==============================================================================
function dajZlecenieWyslane(wiadomosc_id) {
    ajaxGet(ustawZlecWyslane, '/php/get_data/daj_zlec_wyslane.php', false, 'wiadomosc_id=' + wiadomosc_id);
}
function ustawZlecWyslane(json) {
    json = sprawdzBlad(json);
    dane_zlec_wysl = JSON.parse(json).zlecenie;
}

//------------------------------------------------------------------------------
function dajAdresyPelne(nrZlecenia) {
    ajaxGet(ustawAdresyPelne, '/php/get_data/daj_adresy.php', false, 'zlecenie=' + nrZlecenia + '&pelne=true');
}
function ustawAdresyPelne(json) {
    json = sprawdzBlad(json);
    dane_adr_pelne = JSON.parse(json).adresy;
}

//------------------------------------------------------------------------------
function dajKolory(kolor) {
    ajaxGet(ustawMotyw, '/php/webpage/colours.php', true, 'kolor=' + kolor);
}



// FORM NOWY UŻYTKOWNIK
//==============================================================================
//------------------------------------------------------------------------------
function dajGrupy() {
    ajaxGet(ustawGrupy, '/php/get_data/daj_grupy.php', false, '');
}
function ustawGrupy(json) {
    json = sprawdzBlad(json);
    daneGrupy = JSON.parse(json).grupy;
}

//------------------------------------------------------------------------------
function dajKontrahentow() {
    ajaxGet(ustawKontrah, '/php/get_data/daj_kontrahentow.php', false, '');
}
function ustawKontrah(json) {
    json = sprawdzBlad(json);
    daneKontrah = JSON.parse(json).kontrahenci;
}

//------------------------------------------------------------------------------
function zapiszUzytk() {
    var form = $('#form_nowy_uzytk');

    $.post('../php/database/record_user.php',
            {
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
            wynikZapytBazy, false);
}



// FORM ZLECENIA ZAMKNIĘTE
//==============================================================================
//------------------------------------------------------------------------------
function dajComboZlecZamkn() {
    ajaxGet(ustawComboZlecZamkn, '/php/get_data/daj_combo_zlec_zamkn.php', false, '');
}
function ustawComboZlecZamkn(json) {
    json = sprawdzBlad(json);
    daneKlienci = JSON.parse(json).comboZlecZamkn.klient;
    danePrzewozn = JSON.parse(json).comboZlecZamkn.przewoznik;
    daneKierowcy = JSON.parse(json).comboZlecZamkn.kierowca;
    daneSamoch = JSON.parse(json).comboZlecZamkn.sam_nr_rej;
    daneNaczepy = JSON.parse(json).comboZlecZamkn.nacz_nr_rej;
    daneSpedyt = JSON.parse(json).comboZlecZamkn.spedytorzy;
}
//------------------------------------------------------------------------------
function dajZlecZamkn() {
    activateView("closedOrders");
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

    ajaxGet(ustawZlecZamkn, '../php/get_data/daj_samoch_zlec.php', false, args);
}
function ustawZlecZamkn(json) {
    json = sprawdzBlad(json);
    dane_zlecen['closedOrders'] = [];
    dane_zlecen['closedOrders'] = JSON.parse(json).zlec_zamkn;
}



// INNE
//==============================================================================
//------------------------------------------------------------------------------
function sprawdzBlad(json) {
    if (json.substring(0, 20).replace(/\s+/g, '').indexOf("{") != 0)
        dialog(json);
    return json;
}
function wynikZapytBazy(tekst) {
    dialog(tekst);
}

//------------------------------------------------------------------------------
function markMessageAsRead(message) {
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