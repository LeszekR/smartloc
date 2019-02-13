//------------------------------------------------------------------------------
var testPipelinesUsun = 0;

var password;
var lastMsgId;
var nrTel = '607572007';

//------------------------------------------------------------------------------
function testZadanieHaslaTel() {
    var firebaseIdMock = 'testowe_fireb_id';
    var data = new Date();
    var tx = data.getTime().toString().substr(0, 8) + '*18.6136*54.3717*' + firebaseIdMock;
    ajaxPost(setPassword, '../php/msg_phone/phone_http.php', false, 't=' + nrTel + '&w=' + tx);
    ukryjAkcjeSamochodu();
}

//------------------------------------------------------------------------------
function setPassword(msg) {
    tx = msg.split('*');
    password = tx[0].substr(1);
    lastMsgId = parseInt(tx[1]);
    wynikZapytBazy('ostatnia wiadomość: ' + lastMsgId + '   ==> hasło: ' + password);
}

//------------------------------------------------------------------------------
function testWiadomMobil() {

    // tekst wiadomości
    var tx = $("#wiad_tekst").val();
    var typ = tx.substr(0, 1);

    var msgId = '';
    var czas = '';
    var pozycja = '';

    if (typ === 'w') {
        lastMsgId++;
        msgId = lastMsgId;
    }
    if (typ !== 'p') {
        var data = new Date();
        czas = data.getTime().toString().substr(0, 8);
        pozycja = '18.611*54.371';
    }
    tx = typ + msgId + '*' + czas + '*' + pozycja + '*' + tx.substr(2);

    // zgromadzenie plików wybranych do wysłania z wiadomością
    var pliki = $('#wybor_plikow');
    var pliki = $('#wybor_plikow')[0].files;


    var daneWyslij;


    // jeżeli nie ma nic do wysłania
    if ((tx === undefined || tx === '') && pliki.length === 0) {
        dialog(slownik["brak_tekstu_wiadomosci"], true, {type: 'ok'}, 30, 20);
        return;
    }
    // jeżeli nie ma hasła
    else if (password === null || password === '') {
        dialog('Brak hasła');
        return;
    }

    // zapisanie danych w obiekcie FormData dla ajax
    else {
        daneWyslij = new FormData();
        daneWyslij.append('w', tx);
        if (pliki.length > 0) {
            for (var i = 0; i < pliki.length; i++)
                daneWyslij.append('plik' + i, pliki[i]);
        }
    }

    // nr telefonu i hasło
    daneWyslij.append('t', nrTel);
    daneWyslij.append('p', password);

    // wysłanie do serwera
    $.ajax(
            {
                type: 'POST',
                url: "../php/msg_phone/phone_http.php",
                data: daneWyslij,
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy,
                error: httpErrorShow
            });

    ukryjAkcjeSamochodu();
    ukryjWiadomosc();

}

//------------------------------------------------------------------------------
function atrStat() {
    var idTab = [];
    var a;
    var atrybut = "id";
    $("*").each(function () {
        a = $(this).attr(atrybut);
        if (a != undefined)
            idTab[idTab.length] = a;
    });

    var elem;
    (new Set(idTab)).forEach(function (a) {
        elem = $("*[" + atrybut + "=" + "\"" + a + "\"" + "]");
        if (elem.length > 1)
            console.log(a + " - " + elem.length);
//        else
//            console.log(a + " - pojedynczy"); 
    });

    console.log("liczenie elementów z atrybutem \'" + atrybut + "\' zakończono.")
}

//------------------------------------------------------------------------------
function testPostgres() {
    ajaxGet(dialog, '/php/0000_aaa_test_postgres.php', false);
}

//------------------------------------------------------------------------------
function testCron() {

    var daneWyslij;

    // wysłanie do serwera
    $.ajax(
            {
                type: 'POST',
                url: "../php/0000_cron_send_msgs.php",
                data: daneWyslij,
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy,
                error: httpErrorShow
            });
}

//------------------------------------------------------------------------------
function testPotwPrzeczyt() {

    // id wiadomości
    var id = $("#wiad_tekst").val();

    var daneWyslij = new FormData();
    daneWyslij.append('id', id);

    // wysłanie do serwera
    $.ajax(
            {
                type: 'POST',
                url: "../php/msg_office/office_read_confirm.php",
                data: daneWyslij,
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy,
                error: httpErrorShow
            });
}


//------------------------------------------------------------------------------
function testUsunPozOdbioru() {

    var daneWyslij = new FormData();
    daneWyslij.append('samochod_id', 6);

    $.ajax(
            {
                type: 'POST',
                url: "../test/usun_poz_odbioru.php",
                data: daneWyslij,
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy,
                error: httpErrorShow
            });
}
//------------------------------------------------------------------------------
function testUsunOstPozycje() {
    var daneWyslij = new FormData();
    daneWyslij.append('samochod_id', 6);
    $.ajax(
            {
                type: 'POST',
                url: "../test/usun_ost_pozycje.php",
                data: daneWyslij,
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy,
                error: httpErrorShow
            });
}
//------------------------------------------------------------------------------
function testSent() {
    $.ajax(
            {
                type: 'GET',
                url: "../php/testy/sent_receiver.php",
                data: 'w=Test danych GET',
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy
            });

    var tx = 'Test danych POST';
    var daneWyslij = new FormData();
    daneWyslij.append('w', tx);
    $.ajax(
            {
                type: 'POST',
                url: "../php/testy/sent_receiver.php",
                data: daneWyslij,
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy,
                error: httpErrorShow
            });

    $.ajax(
            {
                type: 'PUT',
                url: "../php/testy/sent_receiver.php",
                data: JSON.stringify({w: 'Test danych PUT'}),
                headers: {
                    "Content-Type": "application/json"
                },
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy,
                error: httpErrorShow
            });
}
