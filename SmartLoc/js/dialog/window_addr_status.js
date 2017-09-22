var addrDone;
var addrId;
var markerToggled;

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
    addrId = adr.id;
    addrDone = adr.status === 't';

    // toggle button CAPTION 
    dajElemPoId('prz_adr_status').value = slownik[addrDone ? 'adr_niezrealizow' : 'adr_zrealizow'];


    // window position by the marker
    markerToggled = marker;
    ustawAdrStatus();

    return true;
}

//------------------------------------------------------------------------------
function ustawAdrStatus() {

    if (markerToggled === undefined)
        return;

    var markerAnchor = markerScreenXY(markerToggled, routeMap);

    var window = dajElemPoId('okno_adres_zlec');

    var moveLeft = 0;
    if (markerAnchor.y + window.offsetHeight <= document.body.clientHeight)
        window.style.top = markerAnchor.y + 'px';
    else {
        window.style.top = (markerAnchor.y - window.offsetHeight) + 'px';
        moveLeft = parseFloat(getComputedStyle(dajElemPoId('okno_zlec_zamkn')).fontSize) * 0.5;
    }

    window.style.left = (markerAnchor.x - window.offsetWidth - moveLeft) + 'px';
}

//------------------------------------------------------------------------------
function onAddrStatusChanged() {
    hideAddrStatusWindow();
    markerToggled.getData().adres.status = addrDone ? 'f' : 't';
    markerToggled = undefined;
    addrDone = undefined;
}
