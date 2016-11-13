//------------------------------------------------------------------------------
function dajWiersz(e){
    var wrsz = e.target;
    while (wrsz.tagName != "TR") 
        wrsz = wrsz.parentNode;
    return wrsz;
}

//------------------------------------------------------------------------------
function dajNrZlecenia(e) {
    var wrsz = dajWiersz(e);
    return wrsz.childNodes[5].innerHTML;
}

//------------------------------------------------------------------------------
function pokazPrzebiegZlecenia(e) {
    tworzListeWiadomosci(dajNrZlecenia(e));
    samoch_html.forEach(ukryjElement);
    wiad_html.forEach(pokazElement);
}

