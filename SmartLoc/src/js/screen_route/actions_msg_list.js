function dajWiadomosc(e) {
    var wiad = e.target;
    while (!wiad.classList.contains("wiadom_wych") && !wiad.classList.contains("wiadom_przych"))
        wiad = wiad.parentNode;
    return wiad;
}

//------------------------------------------------------------------------------
function dajWrszDaneWiad(e) {
    return dajWiadomosc(e).wiersz_routeData['wiadomosci'];
}

//------------------------------------------------------------------------------
function klikZdjecieWiad(e) {
    pokazZdjecie(dajWiadomosc(e));
}
