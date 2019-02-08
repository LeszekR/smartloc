/**
 * @class Init
 */


/**
 * @property kolorGUI 
 * @type {Number}
 */
var kolorGUI = 0;
var nowyKolorGUI;

var currentOrderId;
var currentTruckNo;
var oldOrderId = -1;
var samochodWybrany;
var wierszWybrany;

var wlaczEventy = true;
var zaznaczSamochody = true;
var nZaznaczonychAut = 0;

var niedozwoloneZnakiTx = '<\\?php|\\?>|<|>';


//==============================================================================
/**
 * Pobiera słownik do wybranego języka.<br>
 * Pobiera listę samochodów i wyświetla na ekranie.<br>
 * Dodaje akcje do wszystkich przycisków oraz do elementów mapy trasy.
 * @method smartloc_init
 */
function smartloc_init() {
    wczytaj(function () {
        dajSlownik();
        initTruckList();

        addActionsCommon('init');
        addActionsCommon('listaSamochodow');
        addButtonActionsCommon();

        addActions('init');
        addButtonActions();

        addFormFieldActions();

        addEscapeAction();

        dodajAkcjeMapyTrasy();
    });
}

//==============================================================================
/**
 * @method addActionsCommon
 * @param {string} type
 * 
 * - "init" adds actions to screen elements visible independently from the type of view
 * active at the moment
 * - "listaSamochodow" adds actions to the trucklist elements.
 * @return {undefined}
 */
function addActionsCommon(type) {
    switch (type) {
        case "init":
            Array.from(document.getElementById("samoch_nag_body").children).forEach(addActionsHeaders);
            break;

        case "listaSamochodow":
            Array.from(document.getElementById("samoch_lista_body").children).forEach(addActionsTruckListCommon);
            $("#samoch_lista_body :input:checkbox").each(addActionsChkbTruckList);
            break;
    }
}

//------------------------------------------------------------------------------
/**
 * Adds actions to all elements shown independently from the view type shown at
 * the moment.
 * @method addButtonActionsCommon
 * @return {undefined}
 */
function addButtonActionsCommon() {

    var button_acts = [

        // górny pasek - przyciski
        ["prz_showLeftPanel", showLeftPanel],
        ["prz_hideLeftPanel", hideLeftPanel],
        ["prz_pl", jezykPl],
        ["prz_en", jezykEn],
        ["prz_fr", jezykFr],
        ["prz_ustawienia", pokazMenu],

        // menu
        ["prz_zmien_haslo", pokazZmienHaslo],
        ["prz_kolory", pokazKolory],

        // ekran samochody
        ["prz_sam_zaznacz", zaznaczChkb],
        ["prz_sam_zlecenia", pokazMenuZlecZamkn],
        ["prz_sam_odswiez", makeTruckList],

        // menu closed orders
        ["prz_zlec_w_toku", showOrdCurrent],
        ["prz_zlec_zamkniete", pokazOknoZlecZamkn],

        // okno zlecenia zamknięte
        ["prz_zlec_zamkn_moje", ],
        ["prz_zlec_zamkn_ok", showOrdClosed],
        ["prz_zlec_zamkn_anuluj", ukryjOknoZlecZamkn],

        // okno kolory
        ["prz_szary", kolorSzary],
        ["prz_zielony", kolorZielony],
        ["prz_rozowy", kolorRozowy],
        ["prz_blekitny", kolorBlekitny],
        ["prz_kolory_ok", zapiszKolory],
        ["prz_kolory_anuluj", anulujKolory],

        // filtr samochodów
        ["prz_filtr_sam_anuluj", ukryjFiltrSamochodow],
        ["prz_text_combo_1", zamienTekstCombo],
        ["prz_text_combo_2", zamienTekstCombo],
        ["prz_text_combo_3", zamienTekstCombo],
        ["prz_filtr_sam_ok", filtruj],
        ["prz_filtr_wyczysc_wszystkie", odkryjFiltryAllSamoch],
        ["prz_wszystkie", odkryjFiltrKolumnySamoch],
        ["prz_niepuste", ukryjPusteSamoch],
        ["prz_puste", ukryjPelneSamoch],

        // dialog
        ["prz_dialog_ok", ukryjDialog],
        ["prz_dialog_no", ukryjDialog],
        // other dialogue buttons' actions are set while calling 'dialog(...)'
    ];

    button_acts.forEach(function (p) {
//        console.log(p[0]);
        document.getElementById(p[0]).addEventListener('click', p[1]);
    });

    // zaznaczanie kolorem wierszy z wybranym checkboxem
    $("#samoch_lista_body").find("tr").each(function () {
        var wrsz = $(this);
        $(this).find("input[type=checkbox]").change(function () {
            if ($(this).prop("checked") === true) {
                wrsz.addClass("zaznaczChkb");
            }
            else {
                wrsz.removeClass("zaznaczChkb");
            }
            pokazWiadAdresyN();
        });
    });
}

//------------------------------------------------------------------------------
/**
 * Adds actions to trucklist table headers.
 * @method addActionsHeaders
 * @param {div} head
 * @return {undefined}
 */
function addActionsHeaders(head) {
    head.addEventListener('click', sortTrucks);
    head.addEventListener('contextmenu', pokazFiltrSamochodow);
}

//------------------------------------------------------------------------------
function addActionsTruckListCommon(row) {
    row.addEventListener('click', wybierzWierszE);
}

//------------------------------------------------------------------------------
function addActionsChkbTruckList(n, ch) {
    var chkb = $(ch)
    $(ch).change(function () {
        zaznaczWrszDaneSam(chkb);
    });
}
function zaznaczWrszDaneSam(ch) {
    $($(ch).closest('tr')[0]).data('dane_samochodu')['wybierz'] = $(ch).checked;
}

//------------------------------------------------------------------------------
function jezykPl() {
    dajSlownik('pl');
}
function jezykEn() {
    dajSlownik('en');
}
function jezykFr() {
    dajSlownik('en');
}

//==============================================================================
function dajElemPoId(id) {
    return document.getElementById(id);
}

//------------------------------------------------------------------------------
/**
 * Aby szukać rekurencyjnie w głębszych wartwach DOM tego elementu podaj jako argumenty
 * wszystkie pośrednie dzieci łączące z szukanym elementem.<br>
 * Można podać tylko początek szukanego id - funkcja zignoruje numery elementów,
 * które są podawane na końcu.
 * @method dajDzieckoPoId
 * @param {DOM} parentElem
 * @param {string[]} idLista
 * @return {DOM} sought-after child of the parent element
 */
function dajDzieckoPoId(parentElem, idLista) {
    if (!Array.isArray(idLista))
        idLista = [idLista];

    var chldr = parentElem.children;

    var id = idLista[0];
    var inneId = idLista.slice(1);

    for (var i in chldr)
        if (chldr[i].id === id) {
            if (idLista.length > 1)
                return dajDzieckoPoId(chldr[i], inneId);
            else
                return chldr[i];
        }
    return null;
}

//------------------------------------------------------------------------------
 /**
  * Aby szukać rekurencyjnie w głębszych wartwach DOM tego elementu podaj jako argumenty
  * klasy wszystkich pośrednich dzieci łączących z szukanym elementem.
  * @method dajDzieckoPoKlasie 
  * @param {DOM} parentElem
  * @param {string[]} klLista
  * @return {DOM} sought-after child of the parentElem
  */
function dajDzieckoPoKlasie(parentElem, klLista) {
    if (!Array.isArray(klLista)) {
        klLista = [klLista];
    }

    var chldr = parentElem.children;
    var kl = klLista[0];
    var inneKl = klLista.slice(1);

    for (var i in chldr) {
        if (chldr[i].classList !== undefined && chldr[i].classList.contains(kl)) {
            if (klLista.length > 1)
                return dajDzieckoPoKlasie(chldr[i], inneKl);
            else
                return chldr[i];
        }
    }
    return null;
}

//==============================================================================
function wstawOpisy() {
    Array.from(document.querySelectorAll("[data-tx]")).forEach(wstawOpis);
}

//------------------------------------------------------------------------------
function wstawOpisyElementu(nazwa) {
    var element;
    if (typeof nazwa === 'string')
        element = document.getElementById(nazwa);
    else
        element = nazwa;

    Array.from(element.querySelectorAll("[data-tx]")).forEach(wstawOpis);
}

//------------------------------------------------------------------------------
function wstawOpis(element) {
    var indexTekstu = element.dataset.tx;

//    console.log(indexTekstu);

    var tekst = slownik[indexTekstu].replace("~", "<br>");

    if (element.tagName === "INPUT")
        element.setAttribute("value", tekst);
    else
        element.innerHTML = tekst;
}

//==============================================================================
function dajTekstDaty(data) {
    if (data == "")
        return "";
    else {
        var czas;
        czas = new Date(parseInt(data) * 1000);
        czas = czas.toLocaleString(parseInt(czas));
        czas = czas.replace(/:..$/, '');
        return czas;
    }
}

//==============================================================================
function newNode(typ) {
    var w = document.createElement(typ);

    for (var i = 1; i < arguments.length; i++)
        w.setAttribute(arguments[i][0], arguments[i][1]);

    return w;
}

//------------------------------------------------------------------------------
function dodajWezly(wezelParent) {
    for (var i = 1; i < arguments.length; i++)
        wezelParent.appendChild(arguments[i])
}

//==============================================================================
function kolorSzary() {
    nowyKolorGUI = 0;
    dajKolory(nowyKolorGUI);
}
function kolorZielony() {
    nowyKolorGUI = 1;
    dajKolory(nowyKolorGUI);
}
function kolorRozowy() {
    nowyKolorGUI = 2;
    dajKolory(nowyKolorGUI);
}
function kolorBlekitny() {
    nowyKolorGUI = 3;
    dajKolory(nowyKolorGUI);
}

//------------------------------------------------------------------------------
function anulujKolory() {
    if (nowyKolorGUI != kolorGUI) {
        nowyKolorGUI = kolorGUI;
        dajKolory(nowyKolorGUI);
    }
    ukryjKolory();
}
function zapiszKolory() {
    kolorGUI = nowyKolorGUI;
    ukryjKolory();
}

//------------------------------------------------------------------------------
function ustawMotyw() {

    // znalezienie indeksu linku do wymiany
    var head = document.getElementsByTagName("head");
    var i = 0;
    for (var n in head.childNodes)
        if (n.id == "css_kolory")
            break;
        else
            i += 1;

    // stary plik css
    var stary = dajElemPoId("css_kolory");

    // nowy plik css
    var nowy = document.createElement("link");
    nowy.setAttribute("id", "css_kolory");
    nowy.setAttribute("rel", "stylesheet");
    nowy.setAttribute("type", "text/css");
    nowy.setAttribute("href", "../php/webpage/color_picker.php?kolor=" + nowyKolorGUI);

    head[i].replaceChild(nowy, stary);
}

//==============================================================================
// korekta odczytu przycisku myszy w IE
function przyciskMyszy(e) {
    if (!e.which && e.button) {
        if (e.button & 1)
            e.which = 1
        else if (e.button & 4)
            e.which = 2
        else if (e.button & 2)
            e.which = 3
    }
}

//------------------------------------------------------------------------------
/**
 * Correction of mouse position in IE
 * @param {event} e
 */
function pozycjaMyszy(e) {
    if (e.pageX == null && e.clientX != null) {
        var html = document.documentElement
        var body = document.body

        e.pageX = e.clientX + (html.scrollLeft || body && body.scrollLeft || 0)
        e.pageX -= html.clientLeft || 0

        e.pageY = e.clientY + (html.scrollTop || body && body.scrollTop || 0)
        e.pageY -= html.clientTop || 0
    }
}

//==============================================================================
/**
 * Adds ESC action to the documennt: closing dialog window.
 */
function addEscapeAction() {
    document.onkeypress = escZamknijDialog;
    document.onkeydown = escZamknijDialog;
}


//==============================================================================
//function usunZleZnaki() {
//    if (wlaczEventy) {
//        var tx = $("#wiad_tekst").val();
//        tx = tx.replace(/[<>\b(<?p)\b\b(p?)\b]/gi, '');
//        wlaczEventy = false;
//        $("#wiad_tekst").text(tx);
//        wlaczEventy = true;
//    }
//}

//==============================================================================
function zaznaczChkb() {

    // wszystkie widoczne wiersze
    $("#samoch_lista_body").find("tr:not(.ukryj)").each(function () {
        $(this).find("input[type=checkbox]").prop("checked", zaznaczSamochody).change();
    });

    // wszystkie ukryte wiersze
    $("#samoch_lista_body").find("tr.ukryj").each(function () {
        $(this).find("input[type=checkbox]").prop("checked", 'false');
    });

    // zmiana tekstu przycisku
    if (zaznaczSamochody)
        $("#prz_sam_zaznacz").val(slownik["zaden"]);
    else
        $("#prz_sam_zaznacz").val(slownik["wszystkie"]);

    zaznaczSamochody = !zaznaczSamochody;
}

//------------------------------------------------------------------------------
function policzZaznaczone() {
    nZaznaczonychAut = $("#samoch_lista_body").find("input[type=checkbox]:checked").length;
}
