
//------------------------------------------------------------------------------
function samoch_init() {
    console.log("start init");
    document.getElementById("samoch_lista_tab_body").childNodes.forEach(
            function(){this.addEventListener('dblclick', otworzPrzebiegZlecenia);});
}

//------------------------------------------------------------------------------
function otworzPrzebiegZlecenia(id) {
    var ukryj = ["samoch_lista", "samoch_przyciski"];
    var pokaz = ["wiadom_naglowek", "wiadom_lista", "wiadom_przyciski"];
    
    ukryj.forEach(ukryjElement);
    pokaz.forEach(pokazElement);
}

//------------------------------------------------------------------------------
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

