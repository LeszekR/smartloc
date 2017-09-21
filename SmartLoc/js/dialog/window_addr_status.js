var addrDone;

//------------------------------------------------------------------------------
function tworzAdresStatus(marker) {

    var data = marker.getData();

    // message marker - window will not open
    if (data.typ === 'message')
        return false;


    // address
    var adr = data.adres;
    var address =
            adr.kod_2 + '-' + adr.kod + ', ' +
            adr.miasto + ', ' +
            adr.ulica + ' ' + adr.nr_domu + '/' + adr.nr_lokalu;

    dajElemPoId('lab_adr_zlec_kolejn').innerHTML = adr.kolejn;
    dajElemPoId('lab_adr_zlec_kontrah').innerHTML = adr.nazwa_firmy_pelna;
    dajElemPoId('lab_adr_zlec_adres').innerHTML = address;

    // toggle button ACTION (addrDone will be used in POST request in database.js)
    addrDone = adr.status === 't';

    // toggle button CAPTION 
    dajElemPoId('prz_adr_status').value = slownik[addrDone ? 'adr_niezrealizow' : 'adr_zrealizow'];


    // window position by the marker
    var window = dajElemPoId('okno_adres_zlec');
    var markerAnchor = markerScreenXY(marker, routeMap);
    window.left = markerAnchor.x + 'px';
    window.top = markerAnchor.y + 'px';

    return true;
}
