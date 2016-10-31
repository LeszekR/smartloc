/* 
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

//------------------------------------------------------------------------------
var daneJSON = '{ "samochody_z_bazy":[' +
'{"ost_odpyt":"2016-10-31 9:10","status":"r","tel_aktywny":"true","nr_zlec_naszego":"1605278","klient":"Arctic SA","nr_zlec_klienta":"452687 5022.","przewoznik":"Lahn","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","nowa_wiadom":"false","czas_dojazdu":""},' +
'{"ost_odpyt":"2016-10-31 4:10","status":"r","tel_aktywny":"false","nr_zlec_naszego":"1605279","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Lahn","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","nowa_wiadom":"true","czas_dojazdu":""},' +
'{"ost_odpyt":"2016-10-30 14:50","status":"z","tel_aktywny":"false","nr_zlec_naszego":"1605280","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Lahn","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","nowa_wiadom":"true","czas_dojazdu":"150"},' +
'{"ost_odpyt":"2016-10-31 11:40","status":"r","tel_aktywny":"false","nr_zlec_naszego":"1605281","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Fama","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"WW65983","nacz_nr_rej":"XC5007","nowa_wiadom":"false","czas_dojazdu":""},' +
'{"ost_odpyt":"2016-10-31 8:20","status":"z","tel_aktywny":"true","nr_zlec_naszego":"1605282","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Fama","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"WRU0099","nacz_nr_rej":"AAAMYSIO","nowa_wiadom":"false","czas_dojazdu":"1534"},' +
'{"ost_odpyt":"2016-10-31 7:35","status":"p","tel_aktywny":"false","nr_zlec_naszego":"1605283","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Lahn","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"BRDA6666","nacz_nr_rej":"GUCIEK18","nowa_wiadom":"false","czas_dojazdu":"350"},' +
'{"ost_odpyt":"2016-10-31 7:35","status":"p","tel_aktywny":"true","nr_zlec_naszego":"1605284","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Stanuch","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"GDA1818","nacz_nr_rej":"WEW3333A","nowa_wiadom":"true","czas_dojazdu":"15"},' +
'{"ost_odpyt":"2016-10-30 6:30","status":"z","tel_aktywny":"true","nr_zlec_naszego":"1605285","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Fama","kierowca":"Krowa Zenon","sam_nr_rej":"WRU0099","nacz_nr_rej":"GDA1000","nowa_wiadom":"true","czas_dojazdu":"3266"}' +
']}';

var dane = JSON.parse(daneJSON).samochody_z_bazy;

var sortMem = {
    nag_wybierz: true,
    nag_ost_odpyt: true,
    nag_status: true,
    nag_tel_aktywny: true,
    nag_nr_zlec_naszego: true,
    nag_klient: true,
    nag_nr_zlec_klienta: true,
    nag_przewoznik: true,
    nag_kierowca: true,
    nag_sam_nr_rej: true,
    nag_nowa_wiadom: true,
    nag_czas_dojazdu: true,

    kolumna: ""
}

//------------------------------------------------------------------------------
var n = 0;
function tworzListe() {
    
    var lista = "";
    for (i = 0; i < dane.length; i++) {
        lista = lista + tworzWiersz(dane[i]);
    }
    
    var tab = document.getElementById("samoch_tab");
    var nagl = document.getElementById("naglowki").innerHTML;
    tab.innerHTML = "<tr id=\"naglowki\">" + nagl + "</tr>\n" + lista;

    dodajAkcje();
}

//------------------------------------------------------------------------------
function tworzWiersz(wrsz) {
    var wiersz = "<tr id=\"" + wrsz["sam_nr_rej"] + "\">\n";
    wiersz = wiersz + "<td id=\"wybierz\"></td>\n";
    wiersz = wiersz + "<td id=\"ost_odpyt\">" + wrsz["ost_odpyt"] + "</td>\n";
    wiersz = wiersz + "<td id=\"nr_zlec_naszego\">" + wrsz["nr_zlec_naszego"] + "</td>\n";
    wiersz = wiersz + "<td id=\"klient\">" + wrsz["klient"] + "</td>\n";
    wiersz = wiersz + "<td id=\"nr_zlec_klienta\">" + wrsz["nr_zlec_klienta"] + "</td>\n";
    wiersz = wiersz + "<td id=\"przewoznik\">" + wrsz["przewoznik"] + "</td>\n";
    wiersz = wiersz + "<td id=\"kierowca\">" + wrsz["kierowca"] + "</td>\n";
    wiersz = wiersz + "<td id=\"samochod\">" + wrsz["sam_nr_rej"] + " " + wrsz["nacz_nr_rej"] + "</td>\n";
    wiersz = wiersz + "<td id=\"czas_dojazdu\">" + wrsz["czas_dojazdu"] + "</td>\n";
    wiersz = wiersz + "<td id=\"status\">" + wrsz["status"] + "</td>\n";
    wiersz = wiersz + "<td id=\"nowa_wiadom\">" + wrsz["nowa_wiadom"] + "</td>\n";
    wiersz = wiersz + "<td id=\"tel_aktywny\">" + wrsz["tel_aktywny"] + "</td>\n";
    wiersz = wiersz + "</tr>\n\n";
    return wiersz;
}

//------------------------------------------------------------------------------
function dodajAkcje() {
    var naglowki = document.getElementsByTagName("th");
    var nag = "";
    for (var i = 0; i < naglowki.length; i++) {
        nag = naglowki[i];
        nag.addEventListener("click", sortuj);
    }
}

//------------------------------------------------------------------------------
function sortuj(e) {
    
    var naglowek = e.target.id.replace("nag_","");
    sortMem.kolumna = naglowek;
    
    if (sortMem[naglowek])
        dane = dane.sort(sort_up);
    else
        dane = dane.sort(sort_down);
    
    sortMem[naglowek] = !sortMem[naglowek];

    tworzListe();
}

//------------------------------------------------------------------------------
function sort_up(wiersz_1, wiersz_2) {
    if (wiersz_1[sortMem.kolumna] >= wiersz_2[sortMem.kolumna])
        return 1;
    else
        return 0;
}
function sort_down(wiersz_1, wiersz_2) {
    if (wiersz_1[sortMem.kolumna] <= wiersz_2[sortMem.kolumna])
        return 1;
    else
        return 0;
}
}