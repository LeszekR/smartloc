//------------------------------------------------------------------------------
function initOrderList() {
    makeOrderList(false);
    
    // ==> ODKOMENTOWAĆ gdy zostanie obsłużone odświeżanie listy z zachowaniem aktualnego widoku
    // fitlrów, sortowania, przewinięcia, zaznaczonych wierszy itd
//    mainListRefreshTimer = setInterval(refreshOrderList, refreshInterval);
}

//------------------------------------------------------------------------------
function refreshOrderList() {
    makeOrderList(true);
}

//------------------------------------------------------------------------------
function makeOrderList(refresh) {
    getOrders(refresh);

    var listBody = newNode("tbody", ["id", "zlec_lista_body"],["class", "lista_body"]);

    for (i = 0; i < dane_zlec.length; i++)
        listBody.appendChild(makeOrderListRow(i));

    var lista = document.getElementById("zlec_lista");
    lista.innerHTML = "";
    lista.appendChild(listBody);

    addActions("listaZlecen");
}

//------------------------------------------------------------------------------
function makeOrderListRow(i) {

//    var grupa_id = dajCookie('grupa_id');
    var wrsz = dane_zlec[i];

    var nowyWiersz = newNode("tr", ["id", "wiersz_" + i]);
    $(nowyWiersz).data("dane_zlecenia", dane_zlec[i]);
    dane_zlec[i]["wiersz"] = nowyWiersz;
    dane_zlec[i]["wybierz"] = false;

    nowyWiersz.innerHTML = htmlOrderListRow(wrsz);

    return nowyWiersz;
}

//------------------------------------------------------------------------------
function htmlOrderListRow(wrsz) {

    var rw = ""
//    rw = rw + wstawTekst("kierowca", wrsz["kierowca"]);
//    rw = rw + wstawTekst("sam_nr_rej", wrsz["sam_nr_rej"] + " " + wrsz["nacz_nr_rej"]);

    rw = rw + wstawTekst("zlec_klient", wrsz["klient"]);
    rw = rw + wstawTekst("zlec_nr_klienta", wrsz["kli_zlec_nr"]);

    rw = rw + wstawTekst("zlec_term_zalad", wrsz["zal_kli_start_data"] + ' ' + wrsz["zal_kli_start_godz"]);
    rw = rw + wstawTekst("zlec_zalad_kod", wrsz["zal_kod_poczt"]);
    rw = rw + wstawTekst("zlec_miasto_zalad", wrsz["zal_miasto"] + ' (' + wrsz["zal_liczba_miejsc"] + ')');
    
    rw = rw + wstawTekst("zlec_termin_rozlad", wrsz["rozl_kli_start_data"] + ' ' + wrsz["rozl_kli_start_godz"]);
    rw = rw + wstawTekst("zlec_rozlad_kod", wrsz["rozl_kod_poczt"]);
    rw = rw + wstawTekst("zlec_miasto_rozlad", wrsz["rozl_miasto"] + ' (' + wrsz["rozl_liczba_miejsc"] + ')');
    
    rw = rw + wstawTekst("zlec_cena", wrsz["kli_wal"] + ' ' + wrsz["kli_wal"]);
    rw = rw + wstawTekst("zlec_przewoz", wrsz["przewoznik"]);
    
//    rw = rw + wstawTekst("nr_zlec_naszego", wrsz["nr_zlec_naszego"]);
    rw = rw + wstawTekst("zlec_status", wrsz["status"]);
    rw = rw + wstawTekst("zlec_spd", wrsz["sped_kli"] + ' ' + wrsz["sped_auto"]);

    return rw;
}


