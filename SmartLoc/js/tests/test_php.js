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
function testWiadomMobil(tx) {
//    var jq = $.noConflict();
//    var tx = $("#wiad_tekst").val();
//
//    tx = tx.replace(" ", "");
//    tx = tx.replace(/(\n)+/g, ",");
//    tx = tx.split(",");
//    var wiadomosc = {};
//    var el;
//    for (var i = 0; i < tx.length; i++) {
//        el = tx[i].split(":");
//        wiadomosc[el[0]] = el[1];
//    }
//
//
//    $.post("../php/0013_zapisz_wiad_telef.php",
//        {
//            w:tx
////            t:Number(wiadomosc["t"]),
////            c:Number(wiadomosc["c"]),
////            x:Number(wiadomosc["x"]),
////            y:Number(wiadomosc["y"]),
////            w:wiadomosc["w"],
////            i:Number(wiadomosc["i"]),
////            z:wiadomosc["z"],
////            p:wiadomosc["p"],
////            n:Number(wiadomosc["n"]),
////            s:wiadomosc["s"],
////            k:wiadomosc["k"]
//        },
//        wynikZapytBazy);

    // tekst wiadomości
    var tx = $("#wiad_tekst").val();

    // zgromadzenie plików wybranych do wysłania z wiadomością
    var pliki = $('#wybor_plikow');
    var pliki = $('#wybor_plikow')[0].files;


    var daneWyslij;


    // jeżeli nie ma nic do wysłania
    if ((tx === undefined || tx === '') && pliki.length === 0) {
        dialog(slownik["brak_tekstu_wiadomosci"], 30, 20, true);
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

    // wysłanie do serwera
    $.ajax(
            {
                type: 'POST',
                url: "../php/msg_phone/phone_http.php",
                data: daneWyslij,
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy
            });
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
                success: wynikZapytBazy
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
                url: "../php/msg_office\office_read_confirm.php",
                data: daneWyslij,
                cache: false,
                contentType: false,
                processData: false,
                success: wynikZapytBazy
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
                success: wynikZapytBazy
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
                success: wynikZapytBazy
            });
}    

//------------------------------------------------------------------------------
function testZadanieHaslaTel() {
//    var tx = dajElemPoId('#wiad_tekst').innerHTML;
    var nr = Math.floor(Math.random() * 1000);
    var data = new Date();
    var tx = data.getTime() + '*' + '18.613699*54.371708*firebaseId:' + nr;
    ajaxPost(wynikZapytBazy, '../php/msg_phone/phone_http.php', false, 't=607572007&w=' + tx);
}