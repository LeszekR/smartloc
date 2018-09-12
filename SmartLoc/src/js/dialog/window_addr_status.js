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

    var addrType = slownik[adr.zal_rozl === 'zal' ? 'zaladunek' : 'rozladunek'];
    var roomNo = adr.nr_lokalu;
    var address =
            adr.kod_2 + '-' + adr.kod + ', ' +
            adr.miasto + ', ' +
            adr.ulica + ' ' + adr.nr_domu + (roomNo === '' ? '' : ' / ' + roomNo);

    dajElemPoId('lab_adr_zlec_kolejn').innerHTML = addrType + ': ' + adr.kolejn;
    dajElemPoId('lab_adr_zlec_kontrah').innerHTML = adr.nazwa_firmy_pelna;
    dajElemPoId('lab_adr_zlec_adres').innerHTML = address;


    // toggle button ACTION params (addrDone will be used in POST request in database.js)
    addrId = adr.id;
    addrDone = adr.status === 't';


    // toggle button CAPTION 
    dajElemPoId('prz_adr_status').value = slownik[addrDone ? 'adr_niezrealizow' : 'adr_zrealizow'];


    // window position by the marker
    markerToggled = marker;
    positionWindAddrStatus();

    return true;
}

//------------------------------------------------------------------------------
function positionWindAddrStatus() {

    if (markerToggled === undefined)
        return;

    var markerAnchor = markerScreenXY(markerToggled, routeMap);

    var window = dajElemPoId('okno_adres_zlec');

    var moveLeft = window.offsetWidth;
    var moveSgn = 1;

    if (markerAnchor.x - window.offsetLeft < 0) {
        moveLeft = 0;
        moveSgn = -1;
    }

    if (markerAnchor.y + window.offsetHeight <= document.body.clientHeight)
        window.style.top = markerAnchor.y + 'px';
    else {
        window.style.top = (markerAnchor.y - window.offsetHeight) + 'px';
        moveLeft += parseFloat(getComputedStyle(dajElemPoId('okno_zlec_zamkn')).fontSize) * 0.5 * moveSgn;
    }

    window.style.left = (markerAnchor.x - moveLeft) + 'px';
}

//------------------------------------------------------------------------------
function onAddrStatusChanged() {
    hideAddrStatusWindow();

    var newStatus = addrDone ? 'f' : 't';
    markerToggled.getData().adres.status = newStatus;
    markerToggled.setVisited(newStatus);

    markerToggled = undefined;
    addrDone = undefined;
}

//------------------------------------------------------------------------------
function askChangeOrdStatus() {
    var dialogButtonParams = {
        type: 'yes-no',
        actYes: changeOrdStatus,
    }
    dialog(slownik['potwierdz_zamkn_zlec'], true, dialogButtonParams);
}

//------------------------------------------------------------------------------
function changeOrdStatus() {
    ukryjAkcjeSamochodu();
    ukryjDialog();
    updStatusOrd();
    wierszWybrany = undefined;
    makeTruckList();
}
