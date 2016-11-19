//------------------------------------------------------------------------------
function pokazAkcjeSamochodu(e) {
    var evn = e || window.event;
    evn.preventDefault();
    pokazElement("szyba_akcje_samochodu");
}
function ukryjAkcjeSamochodu() {
    ukryjElement("szyba_akcje_samochodu");
}

//------------------------------------------------------------------------------
function dajEventPrawejMyszy(e) {
    var evn = e || window.event;
    evn.preventDefault();
    return evn;
}

//------------------------------------------------------------------------------
function dajNaglowek(evn) {
    var naglowek = evn.target;
    if (naglowek.tagName == "DIV")
        naglowek = naglowek.parentNode;
    return naglowek;
}
