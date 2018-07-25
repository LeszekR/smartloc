//------------------------------------------------------------------------------
function initOrderList() {
    makeOrderList(false);

    // ==> ODKOMENTOWAĆ gdy zostanie obsłużone odświeżanie listy z zachowaniem aktualnego widoku
    // fitlrów, sortowania, przewinięcia, zaznaczonych wierszy itd
//    orderListviewSwitch = setInterval(refreshOrderList, refreshInterval);
}

//------------------------------------------------------------------------------
function refreshOrderList() {
    makeOrderList(true);
}

//------------------------------------------------------------------------------
function makeOrderList(refresh) {
    getOrders(refresh);

    var listBody = newNode("tbody", ["id", "zlec_lista_body"], ["class", "lista_body"]);

    for (i = 0; i < ordUnassignData.length; i++)
        listBody.appendChild(makeOrderListRow(i));

    var lista = document.getElementById("zlec_lista");
    lista.innerHTML = "";
    lista.appendChild(listBody);

    addActions("listaZlecen");
}

//------------------------------------------------------------------------------
function makeOrderListRow(i) {

//    var grupa_id = dajCookie('grupa_id');
    var dane = ordUnassignData[i];

    var nowyWiersz = newNode("tr", ["id", "wiersz_" + i]);
    $(nowyWiersz).data("truckDataAllia", ordUnassignData[i]);
    $(nowyWiersz).data("newRow", true);
    ordUnassignData[i]["wiersz"] = nowyWiersz;
    ordUnassignData[i]["wybierz"] = false;

    htmlOrderListRow(dane);
    
    return nowyWiersz;
}

//------------------------------------------------------------------------------
function htmlOrderListRow(dane) {

    var wiersz = dane["wiersz"];
    var newRow = $(wiersz).data("newRow");

    wstawTekst(wiersz, newRow, "zlec_klient", dane["klient"]);
    wstawTekst(wiersz, newRow, "zlec_nr_klienta", dane["kli_zlec_nr"]);

    wstawTekst(wiersz, newRow, "zlec_term_zalad", dane["zal_kli_end_data"] + '<br>' + formatTime(dane["zal_kli_end_godz"]));
    wstawTekst(wiersz, newRow, "zlec_zalad_kod", formatPostCode(dane["zal_kod_poczt"]));
    wstawTekst(wiersz, newRow, "zlec_miasto_zalad", dane["zal_miasto"] + '<br>(' + dane["zal_liczba_miejsc"] + ')');

    wstawTekst(wiersz, newRow, "zlec_termin_rozlad", dane["rozl_kli_end_data"] + '<br>' + formatTime(dane["rozl_kli_end_godz"]));
    wstawTekst(wiersz, newRow, "zlec_rozlad_kod", formatPostCode(dane["rozl_kod_poczt"]));
    wstawTekst(wiersz, newRow, "zlec_miasto_rozlad", dane["rozl_miasto"] + '<br>(' + dane["rozl_liczba_miejsc"] + ')');

    wstawTekst(wiersz, newRow, "zlec_cena", dane["kli_cena"] + '<br>' + dane["kli_wal"]);
    wstawTekst(wiersz, newRow, "zlec_przewoz", dane["przewoznik"]);

//    wstawTekst(wiesrz, newRow, "nr_zlec_naszego", wrsz["nr_zlec_naszego"]);
    wstawTekst(wiersz, newRow, "zlec_status", dane["status"]);
    wstawTekst(wiersz, newRow, "zlec_spd", dane["sped_kli"] + '<br>' + dane["sped_auto"]);

    $(wiersz).data("newRow", false);
}

//------------------------------------------------------------------------------
function formatPostCode(kod_poczt) {
    var kod = kod_poczt.split("-");
    return kod[0] + '<br>' + kod[1];
}

//------------------------------------------------------------------------------
function formatTime(time) {
    if (time === '') return '';
    
    var t = time.split(":");
    return t[0] + ':' + t[1];
}

