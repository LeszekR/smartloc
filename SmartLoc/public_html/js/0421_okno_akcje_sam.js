//------------------------------------------------------------------------------
function pokazAkcjeSamochodu(e) {
    var evn = e || window.event;
    evn.preventDefault();
    widocznoscAkcjiSamochodu(true);
}
function ukryjAkcjeSamochodu() {
    widocznoscAkcjiSamochodu(false);
}

function widocznoscAkcjiSamochodu(czyPokazac) {
    var klasy = document.getElementById("okno_akcje_samochodu").classList;
    if (czyPokazac) {
        klasy.add("pokaz");
        klasy.remove("ukryj");
    } else {
        klasy.remove("pokaz");
        klasy.add("ukryj");
    }
}

//------------------------------------------------------------------------------
