var kolorGUI = 0;
var nowyKolorGUI;

var currentOrderId;
var samochodWybrany;
var wierszWybrany;

var wlaczEventy = true;
var zaznaczSamochody = true;
var nZaznaczonychAut = 0;


//==============================================================================
function smartloc_init() {
    wczytaj(function () {
        dajSlownik();
        initMainList();

        addActionsCommon('init');
        addButtonActionsCommon();

        addActions('init');
        addButtonActions();

        addFormFieldActions();
        addValidOrdClosed();

        addEscapeAction();
    });
}

//==============================================================================
function addActionsCommon(type) {
    switch (type) {
        case "init":
        {
            Array.from(document.getElementById("samoch_nag_body").children).forEach(addActionsHeaders);
            Array.from(document.getElementById("samoch_lista_body").children).forEach(addActionsTruckListCommon);
            $("#samoch_lista_body :input:checkbox").each(addActionsChkbTruckList);
            addButtonActionsCommon();

//             ==> TODO; DOKOŃCZYĆ: ustawianie akcji enter i esc dla okien dialogowych i wszystkich innych
//            document.getElementById("smartloc").addEventListener("keypress", function(){
//               var a = document.activeElement;
//               var b = a.tagName;
//               var c = a + b;
//            });
//            document.getElementById("szyba").addEventListener("keypress", function(){
//               var a = document.activeElement;
//               var b = a.tagName;
//               var c = a + b;
//            });            setKeydownAction('okno_dialog', 'enter', ukryjDialog);
            break;
        }
        case "listaSamochodow":
        {
            Array.from(document.getElementById("samoch_lista_body").children).forEach(addActionsTruckListCommon);
            break;
        }
    }
}

//------------------------------------------------------------------------------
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
        ["prz_sam_odswiez", refreshMainListGui],
        
        // menu closed orders
        ["prz_zlec_zamkniete", pokazZlecZamkn],
        
        // okno zlecenia zamknięte
        ["prz_zlec_zamkn_moje", ],
        ["prz_zlec_zamkn_ok", dajZlecZamkn],
        ["prz_zlec_zamkn_anuluj", ukryjZlecZamkn],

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
function addActionsHeaders(head) {
    head.addEventListener('click', sortuj);
    head.addEventListener('contextmenu', pokazFiltrSamochodow);
}

//------------------------------------------------------------------------------
function addActionsTruckListCommon(row) {
    row.addEventListener('click', wybierzWiersz);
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
// aby szukać rekurencyjnie w głębych wartwach DOM tego elementu podaj jako argumenty
// wszystkie pośrednie dzieci łączące z szukanym elementem
// można podać tylko początek szukanego id - funkcja zignoruje numery elementów
// które są podawane na końcu.
//
function dajDzieckoPoId(parentElem, idLista) {
    if (!Array.isArray(idLista)) {
        idLista = [idLista];
    }

    var chldr = parentElem.children;

    var id = idLista[0];
    var inneId = idLista.slice(1);

    for (var i in chldr)
        if (chldr[i].id == id) {
            if (idLista.length > 1)
                return dajDzieckoPoId(chldr[i], inneId);
            else
                return chldr[i];
        }
    return null;
}

//------------------------------------------------------------------------------
// aby szukać rekurencyjnie w głębych wartwach DOM tego elementu podaj jako argumenty
// klasy wszystkich pośrednich dzieci łączących z szukanym elementem.
//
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
function pokazElement(nazwa) {
    var elementy = nazwa.split(",");
    for (var i = 0; i < elementy.length; i++)
        document.getElementById(elementy[i]).classList.remove("ukryj");
//    var elem = document.getElementById(nazwa);
//    elem.classList.remove("ukryj");
}
function ukryjElement(nazwa) {
    var elementy = nazwa.split(",");
    for (var i = 0; i < elementy.length; i++)
        document.getElementById(elementy[i]).classList.add("ukryj");
//    var elem = document.getElementById(nazwa);
//    elem.classList.add("ukryj");
}
function pokazElementy(elementy) {
    for (var i = 0; i < elementy.length; i++)
        $('#' + elementy[i]).show();
}
function ukryjElementy(elementy) {
    for (var i = 0; i < elementy.length; i++)
        $('#' + elementy[i]).hide();
}

//==============================================================================
function wstawOpisy() {
    Array.from(document.querySelectorAll("[data-tx]")).forEach(wstawOpis);
}
function wstawOpisyElementu(element) {
    Array.from(element.querySelectorAll("[data-tx]")).forEach(wstawOpis);
}
function wstawOpis(element) {
    var indexTekstu = element.dataset.tx;

//    console.log(indexTekstu);

    var tekst = slownik[indexTekstu].replace("~", "<br>");

    if (element.tagName == "INPUT")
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
    nowy.setAttribute("href", "../php/webpage/colours.php?kolor=" + nowyKolorGUI);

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
// korekta odczytu położenia myszy w IE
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

//------------------------------------------------------------------------------
function wybierzWiersz(e) {
    currentOrderId = dajNrZlecenia(e);

    if (wierszWybrany !== undefined && wierszWybrany.classList !== null)
        wierszWybrany.classList.remove('wybrany');

    wierszWybrany = e.target.parentNode;
    wierszWybrany.setAttribute("class", 'wybrany');

    if (!$("#okno_wiadomosc").hasClass("ukryj"))
        ustawAdresyWiadomosc();
}

//------------------------------------------------------------------------------
function usunZleZnaki() {
    if (wlaczEventy) {
        var tx = $("#wiad_tekst").val();
        tx = tx.replace(/[<>\b(<?p)\b\b(p?)\b]/gi, '');
        wlaczEventy = false;
        $("#wiad_tekst").text(tx);
        wlaczEventy = true;
    }
}

//------------------------------------------------------------------------------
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

//------------------------------------------------------------------------------
function refreshMap(map) {
    if (map != null) {
        google.maps.event.trigger(map, "resize");
    }
}


var oldLeftWidth = null;
var oldRightWidth = null;

//------------------------------------------------------------------------------
function showLeftPanel() {

    $("#prawa").animate({
        width: oldRightWidth
    }, 400, function () {
        refreshMap(truckMap);
        if (routeMap != null) {
            refreshMap(routeMap);
        }
    });

    $("#prawa_przyciski").animate({
        width: oldRightWidth
    }, 400);



    $(".lewa_glowna").animate({
        width: oldLeftWidth
    }, 400);

    $("#lewa_przyciski").animate({
        width: oldLeftWidth
    }, 400);


//    $(".lewa_glowna").animate({
//        width: oldLeftWidth
//    }, 400, function () {
////        $("#lewa>*").css("width", "100%");
//    });
//
//    $("#lewa_przyciski").animate({
//        width: oldLeftWidth
//    }, 400, function () {
////        $("#lewa_przyciski").css("overflow", "auto");
//    });


    ukryjElement("prz_showLeftPanel");
    pokazElement("prz_hideLeftPanel");
}

//------------------------------------------------------------------------------
function hideLeftPanel() {
    if (oldLeftWidth === null) {
        oldLeftWidth = $("#lewa").css("width");
        oldRightWidth = $("#prawa").css("width");
    }

//    $("#lewa>*").css("width", $("#lewa").width() + "px");
    $("#lewa").animate({
        width: '0%'
    }, 400);

    $("#lewa_przyciski").css("overflow", "hidden");
    $("#lewa_przyciski").animate({
        width: '0%'
    }, 400);


    $("#prawa").animate({
        width: '100%'
    }, 400, function () {
        google.maps.event.trigger(truckMap, "resize");
        if (routeMap != null)
            google.maps.event.trigger(routeMap, "resize");
    });

    $("#prawa_przyciski").animate({
        width: '100%'
    }, 400);

    ukryjElement("prz_hideLeftPanel");
    pokazElement("prz_showLeftPanel");
}

//------------------------------------------------------------------------------
function addEscapeAction() {
    document.onkeypress = escZamknijDialog;
    document.onkeydown = escZamknijDialog;
}

//------------------------------------------------------------------------------
function escZamknijDialog(evt) {
    evt = evt || window.event;
    var isEscape = false;
    if ("key" in evt) {
        isEscape = (evt.key == "Escape" || evt.key == "Esc");
    }
    else {
        isEscape = (evt.keyCode == 27);
    }

    if (isEscape) {
        ukryjElement('szyba');
        $('#szyba .okno').each(function() {
            ukryjElement($(this).attr('id'));
        });
    }
}
