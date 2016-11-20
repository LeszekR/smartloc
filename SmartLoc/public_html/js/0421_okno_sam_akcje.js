//------------------------------------------------------------------------------
function pokazAkcjeSamochodu(e) {
    var evn = e || window.event;
    evn.preventDefault();
    tworzAkcjeSamochodu(e.target.parentNode);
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

//------------------------------------------------------------------------------
function tworzAkcjeSamochodu(powiazanyWrsz) {
    var wezly = powiazanyWrsz.children;
    
    var przewoznik = wezly["td_przewoznik"].innerHTML;
    dajElemPoId("akc_sam_przewoznik").children[0].innerHTML = przewoznik;

    var kierowca = wezly["td_kierowca"].innerHTML;
    dajElemPoId("akc_sam_kierowca").children[0].innerHTML = kierowca;
    
    
    var zestawTx = wezly["td_sam_nr_rej"].innerHTML;

    var sam_nr_rej, nacz_nr_rej, zestawTx;
    if (zestawTx.replace(" ", "") != "") {
        zestawTx = zestawTx.split(" ");
        sam_nr_rej = zestawTx[0];
        if (zestawTx.length > 1)
            nacz_nr_rej = " / " + zestawTx[1];

        zestawTx = sam_nr_rej + nacz_nr_rej;
    }
    dajElemPoId("akc_sam_zestaw").children[0].innerHTML = zestawTx;
}