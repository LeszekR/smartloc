function ukryjElement(nazwa) {
    var elem = document.getElementById(nazwa);
    elem.classList.add("ukryj");
    elem.classList.remove("pokaz");
}
function pokazElement(nazwa) {
    var elem = document.getElementById(nazwa);
    elem.classList.add("pokaz");
    elem.classList.remove("ukryj");
}

//------------------------------------------------------------------------------
function DajTekstDaty(data) {
    var czas;
    czas = new Date(parseInt(data) * 60000);
    czas = czas.toLocaleString(parseInt(czas));
    czas = czas.replace(/:..$/,'');
    return czas;
}