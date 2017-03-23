function dajWiadomosc(e) {
    var wiad = e.target;
    while (!wiad.classList.contains("wiadom_wych") && !wiad.classList.contains("wiadom_przych"))
        wiad = wiad.parentNode;
    return wiad;
}

//------------------------------------------------------------------------------
function dajWrszDaneWiad(e) {
    return dajWiadomosc(e).wiersz_dane_wiad;
}

//------------------------------------------------------------------------------
function klikZdjecieWiad(e) {
    pokazZdjecie(dajWiadomosc(e));
}

//------------------------------------------------------------------------------
function showMessage(e) {
    var dane = dane_wiad[dajWrszDaneWiad(e)];

    var tx;
    if (dane['zlec'] === 'f')
        tx = dane['tresc'];
    else {
        dajZlecenieWyslane(dane['id_wiad']);
        tx = dane_zlec_wysl;
    }
    
    $('#wiad_tekst').val(tx);
    pokazWiadomosc();
}
