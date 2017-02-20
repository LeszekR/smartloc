//------------------------------------------------------------------------------
function dajWiersz(e) {
    var wrsz = e.target;
    while (wrsz.tagName != "TR")
        wrsz = wrsz.parentNode;
    return wrsz;
}

//------------------------------------------------------------------------------
function dajNrZlecenia(e) {
    var wrsz = dajWiersz(e);
    return $(wrsz).data('dane_samochodu')['nr_zlec_naszego'];
}

//------------------------------------------------------------------------------
function dajNrRejNrZlec(e) {
    var wrsz = dajWiersz(e);
    return $(wrsz).data('dane_samochodu')['sam_nr_rej'];
}


