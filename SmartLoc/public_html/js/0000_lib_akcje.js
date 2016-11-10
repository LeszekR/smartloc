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
