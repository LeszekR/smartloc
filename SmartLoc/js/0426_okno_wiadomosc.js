//------------------------------------------------------------------------------
function testWiadomMobil(tx) {
//    var jq = $.noConflict();
    var tx = $("#wiad_tekst").val();
    
    tx = tx.replace(" ", "");
    tx = tx.replace(/(\n)+/g, "");
    tx = tx.split(",");
    var wiadomosc = {};
    var el;
    for (var i = 0; i < tx.length; i++) {
        el = tx[i].split(":");
        wiadomosc[el[0]] = el[1];
    }

    
    $.post("../php/0011_zapisz_pozycje.php",
            {
                t:Number(wiadomosc["t"]),
                c:Number(wiadomosc["c"]),
                x:Number(wiadomosc["x"]),
                y:Number(wiadomosc["y"]),
                w:wiadomosc["w"],
                i:Number(wiadomosc["i"]),
                z:wiadomosc["z"],
                p:wiadomosc["p"],
                n:Number(wiadomosc["n"]),
                s:wiadomosc["s"],
                k:wiadomosc["k"]
            },
            wynikZapytBazy);
}

//------------------------------------------------------------------------------
function wyslijWiadomosc(tx) {

    // usunięcie niedozwolonych znaków z tekstu wiadomości
    /* to ma się wykonać po każdej zmianie tekstu w textarea */

    // jeżeli tekst jest pusty - dialog, że nie ma nic do wysłania
    /* utworzyć funkcję wyświetlającą dialog */

    // utworzenie tablicy adresatów


    // wysłanie do serwera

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

