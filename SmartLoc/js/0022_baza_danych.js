//------------------------------------------------------------------------------
// ewentualne ARGUMENTY do zapytania http trzeba podać jako gotowy STRING 
// w postaci "zmienna=wartosc&zmienna=wartosc&..."
// 
// ewentualne NAGŁOWKI do zapytania http trzeba podać jako dodatkowe argumenty 
// tej funkcji w postaci "naglowek=tresc" i oddzielić kolejnymi przecinkami
//
function ajaxGet(funkcja, url, async, argumenty = '') {

    if (argumenty != '')
        url += "?" + argumenty;

    var xhttp = new XMLHttpRequest();
    xhttp.open("GET", url, async);

    dodajNaglowki(xhttp, arguments);

    xhttp.onreadystatechange = function () {
        if (this.readyState == 4 && this.status == 200)
            funkcja(this.responseText);
    };
    xhttp.send();
}

//------------------------------------------------------------------------------
function ajaxPost(funkcja, url, async, argumenty = '') {

    var xhttp = new XMLHttpRequest();
    xhttp.open("POST", url, async);

    dodajNaglowki(xhttp, arguments);

    xhttp.onreadystatechange = function () {
        if (this.readyState == 4 && this.status == 200)
            funkcja(this.responseText);
    };
    xhttp.send(argumenty);
}

//------------------------------------------------------------------------------
function dodajNaglowki(xhttp, arg) {
    if (arg.length > 5) {
        var i = 5, naglowek;
        do {
            naglowek = arg[i].split('=');
            xhttp.setRequestHeader(naglowek[0], naglowek[1]);
            i++;
        } while (i < arg.length)
    }
}

//------------------------------------------------------------------------------
function dajSlownik(jezyk) {
    if (jezyk == undefined)
        ajaxGet(ustawSlownik, '/php/0000_slownik.php', false);
    else
        ajaxGet(ustawSlownik, '/php/0000_slownik.php', true, 'jezyk=' + jezyk);
}
function ustawSlownik(json) {
    json = sprawdzBlad(json);
    slownik = JSON.parse(json);
    wstawOpisy();
}

//------------------------------------------------------------------------------
function dajSamochody() {
    ajaxGet(ustawSamochody, '/php/0003_daj_samoch_zlec.php', false);
}
function ustawSamochody(json) {
    json = sprawdzBlad(json);
//    dialog(json);
    dane_sam = JSON.parse(json).samochody;
}

//------------------------------------------------------------------------------
function dajWiadomosci(nrZlecenia) {
    ajaxGet(ustawWiadomosci, '/php/0003_daj_wiadomosci.php', false, 'zlecenie=' + nrZlecenia);
}
function ustawWiadomosci(json) {
    json = sprawdzBlad(json);
    dane_wiad = JSON.parse(json).wiadomosci;
}

//------------------------------------------------------------------------------
function dajPozycjeAll(nrZlecenia) {
    ajaxGet(ustawPozycjeAll, '/php/0003_daj_pozycje.php', false, 'zlecenie=' + nrZlecenia);
}
function ustawPozycjeAll(json) {
    json = sprawdzBlad(json);
    dane_poz = JSON.parse(json).pozycje;
}

//------------------------------------------------------------------------------
function dajAdresy(nrZlecenia) {
    ajaxGet(ustawAdresy, '/php/0003_daj_adresy.php', false, 'zlecenie=' + nrZlecenia);
}
function ustawAdresy(json) {
    json = sprawdzBlad(json);
    dane_adr = JSON.parse(json).adresy;
}

//------------------------------------------------------------------------------
function dajAdresyPelne(nrZlecenia) {
    ajaxGet(ustawAdresyPelne, '/php/0003_daj_adresy.php', false, 'zlecenie=' + nrZlecenia + '&pelne=true');
}
function ustawAdresyPelne(json) {
    json = sprawdzBlad(json);
    dane_adr_pelne = JSON.parse(json).adresy;
}

//------------------------------------------------------------------------------
function dajKolory(kolor) {
    ajaxGet(ustawMotyw, '/php/0002_kolory.php', true, 'kolor=' + kolor);
}

//------------------------------------------------------------------------------
function sprawdzBlad(json) {
    if (json.indexOf("{") != 0)
        dialog(json);
    return json;
}
function wynikZapytBazy(tekst) {
    dajElemPoId("dialog_tresc").innerHTML = tekst;
    pokazDialog();
//    dialog(tekst);
}

