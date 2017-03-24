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
    
    zlecenieWybrane = $(powiazanyWrsz).data('dane_samochodu')['nr_zlec_naszego'];
    
    var przewoznik = dajDzieckoPoKlasie(powiazanyWrsz, "przewoznik").innerHTML;
    dajElemPoId("akc_sam_przewoznik").children[0].innerHTML = przewoznik;

    var kierowca = dajDzieckoPoKlasie(powiazanyWrsz, "kierowca").innerHTML;
    dajElemPoId("akc_sam_kierowca").children[0].innerHTML = kierowca;
    
    var zestawTx = dajDzieckoPoKlasie(powiazanyWrsz, "sam_nr_rej").innerHTML;

    var sam_nr_rej, nacz_nr_rej, zestawTx;
    if (zestawTx.replace(" ", "") != "") {
        zestawTx = zestawTx.split(" ");
        sam_nr_rej = zestawTx[0];
        samochodWybr = sam_nr_rej;
        if (zestawTx.length > 1)
            nacz_nr_rej = " / " + zestawTx[1];

        zestawTx = sam_nr_rej + nacz_nr_rej;
    }
    else 
        samochodWybr = zestawTx;
    
    dajElemPoId("akc_sam_zestaw").children[0].innerHTML = zestawTx;
}

//------------------------------------------------------------------------------
function sendActivationSms() {
    ajaxPost(wynikZapytBazy, '../php/msg_phone/send_activating_sms.php', true, 'sam_nr_rej=' + samochodWybr);
    ukryjAkcjeSamochodu();
}