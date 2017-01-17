//------------------------------------------------------------------------------
function htmlWiadomosci(zlec, nr_zlecenia, zalad_termin, rozlad_termin, zalad, rozlad) {

    // wstawienie danych zlecenia do nagłówków wiadomości
    document.getElementById("wiad_nr_zlec_naszego").innerHTML = nr_zlecenia;
//    document.getElementById("wiad_przewoznik").innerHTML = zlec["przewoznik"];
//    document.getElementById("wiad_klient").innerHTML = zlec["klient"];
//    document.getElementById("wiad_nr_zlec_klienta").innerHTML = zlec["nr_zlec_klienta"];
    document.getElementById("wiad_kierowca").innerHTML = zlec["kierowca"];
    document.getElementById("wiad_sam_nr_rej").innerHTML = zlec["sam_nr_rej"];
    document.getElementById("wiad_nacz_nr_rej").innerHTML = zlec["nacz_nr_rej"];
    document.getElementById("zal_termin").innerHTML = zalad_termin;
    document.getElementById("rozl_termin").innerHTML = rozlad_termin;
    document.getElementById("zal_miasto").innerHTML = zalad;
    document.getElementById("rozl_miasto").innerHTML = rozlad;
}

