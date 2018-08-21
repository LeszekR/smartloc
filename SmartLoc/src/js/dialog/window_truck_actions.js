//------------------------------------------------------------------------------
//function dajEventPrawejMyszy() {
//    var evn = arguments[0];
function dajEventPrawejMyszy(e) {
    var evn = e || window.event;
    evn.preventDefault();
    return evn;
}

//------------------------------------------------------------------------------
function dajNaglowek(e) {
    var evn = dajEventPrawejMyszy(e);
//function dajNaglowek(evn) {
    var naglowek = evn.target;
    if (naglowek.tagName == "DIV")
        naglowek = naglowek.parentNode;
    return naglowek;
}

//------------------------------------------------------------------------------
function tworzAkcjeSamochodu() {
    
    var przewoznik = dajDzieckoPoKlasie(wierszWybrany, "przewoznik").innerHTML;
    dajElemPoId("akc_sam_przewoznik").children[0].innerHTML = przewoznik;

    var kierowca = dajDzieckoPoKlasie(wierszWybrany, "kierowca").innerHTML;
    dajElemPoId("akc_sam_kierowca").children[0].innerHTML = kierowca;
    
    var zestawTx = dajDzieckoPoKlasie(wierszWybrany, "sam_nr_rej").innerHTML;

    var sam_nr_rej, nacz_nr_rej, zestawTx;
    if (zestawTx.replace(" ", "") != "") {
        zestawTx = zestawTx.split(" ");
        sam_nr_rej = zestawTx[0];
        samochodWybrany = sam_nr_rej;
        if (zestawTx.length > 1)
            nacz_nr_rej = " / " + zestawTx[1];

        zestawTx = sam_nr_rej + nacz_nr_rej;
    }
    else 
        samochodWybrany = zestawTx;
    
    dajElemPoId("akc_sam_zestaw").children[0].innerHTML = zestawTx;
}

//------------------------------------------------------------------------------
function sendActivationSms() {
    ajaxPost(wynikZapytBazy, '../php/msg_phone/send_activating_sms.php', true, 'sam_nr_rej=' + samochodWybrany);
    ukryjAkcjeSamochodu();
}