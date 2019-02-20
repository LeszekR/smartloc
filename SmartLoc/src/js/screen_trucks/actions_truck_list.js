
// SHOWING ROUTE
//==============================================================================
function pokazPrzebiegZlecenia(e) {
    wczytaj(function () {
        zaznaczWiersz(e.target.parentNode);
        showRoute();
    });
}


// SELECTING A ROW
//==============================================================================
function wybierzWiersz(wiersz) {

    // if the row has marker - fire its 'selected' event - it will then fire 'zaznaczWiersz'
    marker = $(wiersz).data('dane_samochodu')['marker'];
    if (marker !== undefined)
        marker.setSelection(true);

//    // the row has no marker
//    else
        zaznaczWiersz(wiersz);
}

//------------------------------------------------------------------------------
function zaznaczWiersz(wiersz) {

    // clicked row has already been marked
    if (wiersz === wierszWybrany)
        return;

    var marker;

    // clear marking of the previously clicked row
    if (wierszWybrany !== undefined) {

        if (wierszWybrany.classList !== undefined)
            wierszWybrany.classList.remove('wybrany');

        marker = $(wierszWybrany).data('dane_samochodu')['marker'];
        if (marker !== undefined)
            marker.setSelection(false);
    }

    // set currentOrder and currentRow
    if (wiersz !== undefined) {
        currentOrderId = dajNrZleceniaWr(wiersz);
        currentTruckNo = dajNrRejWr(wiersz);
        wierszWybrany = wiersz;
        wierszWybrany.setAttribute("class", 'wybrany');
        przewinDoElementu(wiersz, $("#samoch_lista"));
    }
    else {
        currentOrderId = undefined;
        wierszWybrany = undefined;
    }


    // set message window order address
    if (!$("#okno_wiadomosc").hasClass("ukryj"))
        ustawAdresyWiadomosc();
}

//------------------------------------------------------------------------------
function wybierzWierszE(e) {
    wybierzWiersz(dajWiersz(e));
}


// GETTING TABLE ROW DATA
//==============================================================================
function dajWiersz(e) {
    var wrsz = e.target;
    while (wrsz.tagName !== "TR")
        wrsz = wrsz.parentNode;
    return wrsz;
}

//------------------------------------------------------------------------------
function dajNrZlecenia(e) {
    var wrsz = dajWiersz(e);
    return dajNrZleceniaWr(wrsz);
}

//------------------------------------------------------------------------------
function dajNrZleceniaWr(wrsz) {
    return $(wrsz).data('dane_samochodu')['nr_zlec_naszego'];
}

//------------------------------------------------------------------------------
function dajNrRejWiersza(e) {
    var wrsz = dajWiersz(e);
    return dajNrRejWr(wrsz);
}

//------------------------------------------------------------------------------
function dajNrRejWr(wrsz) {
    return $(wrsz).data('dane_samochodu')['sam_nr_rej'];
}


