//------------------------------------------------------------------------------
function DajWiersz(e){
    var wrsz = e.target;
    while (wrsz.tagName != "TR") 
        wrsz = wrsz.parentNode;
    return wrsz;
}

//------------------------------------------------------------------------------
function DajNrZlecenia(e) {
    var wrsz = DajWiersz(e);
    return wrsz.childNodes[5].innerHTML;
}

//------------------------------------------------------------------------------
function pokazPrzebiegZlecenia(e) {
    tworzListeWiadomosci(DajNrZlecenia(e));
    samoch_html.forEach(ukryjElement);
    wiad_html.forEach(pokazElement);
}

