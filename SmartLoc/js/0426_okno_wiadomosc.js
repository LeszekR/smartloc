//------------------------------------------------------------------------------
function ustawAdresyWiadomosc() {

    if (zlecenieWybrane === undefined )
        return;

    dajAdresyPelne(zlecenieWybrane);

    var zalad = "", rozlad = "";

    dane_adr_pelne.forEach(function (miejsce) {
        if (miejsce["zal_rozl"] == "zal")
            zalad = zalad + pelnyAdres(miejsce) + "<br>";
        else
            rozlad = rozlad + pelnyAdres(miejsce) + "<br>";
    });

    zalad = zalad.substring(0, zalad.length - 4);
    rozlad = rozlad.substring(0, zalad.length - 4);

    $('#wiad_zaladunek h2').html(zalad);
    $('#wiad_rozladunek h2').html(rozlad);
}

function pelnyAdres(miejsce) {
    var adres =
            miejsce["kod"] + "-" +
            miejsce["kod_2"] + " " +
            miejsce["miasto"] + ", " +
            miejsce["ulica"] + " " +
            miejsce["nr_domu"] + "/" +
            miejsce["nr_lokalu"];

    return adres;
}

//------------------------------------------------------------------------------
function dajSamNrRej(element) {
    var wr = element.closest("tr");
    return element.closest("tr").data("dane_samochodu")["sam_nr_rej"];
}

//------------------------------------------------------------------------------
function wyslijWiadomosc() {

    // usunięcie niedozwolonych znaków z tekstu wiadomości
    var tx = $("#wiad_tekst").val();
    /* to ma się wykonać po każdej zmianie tekstu w textarea */


    // jeżeli tekst jest pusty - dialog, że nie ma nic do wysłania
    if (tx == undefined || tx == '') {
        dialog(slownik["brak_tekstu_wiadomosci"], 30, 20, true);
        return;
    }

    // utworzenie tablicy adresatów
    // ... najpierw pobierani się adresaci, gdzie zaznaczono checkbox
    var samochody = '';
    var sam;
    $("#samoch_lista_body").find("input[type=checkbox]:checked").each(function () {
        sam = dajSamNrRej($(this));
        if (sam != '')
            samochody += sam + ",";
    })

    
    // ... jeżeli nie zaznaczono żadnego checkboxu to pobierany jest samochód wybrany klinięciem wiersza
    if (samochody === '') {
        $("#samoch_lista_body").find("tr.wybrany").each(function () {
            sam = dajSamNrRej($(this));
            if (sam != '')
                samochody += sam + ",";
        })
    }

    
    // jeżeli nie znaleziono adresatów - dialog
    if (samochody === '') {
        dialog(slownik["nie_wybrano_aut"], 30, 20, true);
        return;
    } else
        samochody = samochody.substr(0, samochody.length - 1);


    // wysłanie do serwera
    $.post("../php/0012_zapisz_wiad_biura.php",
    {
        r: samochody,
        w: tx
    },
    wynikZapytBazy);
}

/* ---------------------------
 ------------------------------
 #wysl_wiad_czas_odb{}
 #wysl_wiad_liczba_wyslan{}
 #wysl_wiad_ostatnio_wyslano{}
 
 #wysl_wiad_nasze_zlecenie{}
 #wysl_wiad_przewoznik{}
 #wysl_wiad_kierowca{}
 #wysl_wiad_zestaw{}
 
 #wysl_wiad_nr_zlecenia_klienta{}
 #wysl_wiad_klient{}
 
 #wysl_wiad_zaladunek{}
 #wysl_wiad_rozladunek{}
 */

function wczytajWiadomosc() {

}

//------------------------------------------------------------------------------
function przeslijDalej() {

}

//------------------------------------------------------------------------------
function smsWiadomosc() {

}

//------------------------------------------------------------------------------
function oczyscTekst() {

}

//------------------------------------------------------------------------------
function wiadTekst() {

}
function wiadCzyZaladunek() {

}
function wiadCzyZaladunek() {

}
function wiadWlaczApk() {

}
function wiadZadzwon() {

}

