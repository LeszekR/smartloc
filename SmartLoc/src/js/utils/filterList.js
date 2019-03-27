//------------------------------------------------------------------------------
function dajPustyFiltr() {
    return {
        operat1: "", operat2: "", operat3: "",
        krytCombo1: "", krytCombo2: "", krytCombo3: "",
        krytTekst1: "", krytTekst2: "", krytTekst3: "",
        combo1: true, combo2: true, combo3: true,
        spojnik1: "oraz", spojnik2: "oraz"
    };
}

//------------------------------------------------------------------------------
function tworzFiltrSamochodow(e) {

    // ustawienie okna filtra względem nagłówka, który je wywołuje
//    var naglowek = dajNaglowek(dajEventPrawejMyszy());
    var naglowek = dajNaglowek(e);
    filtColumn = naglowek.id.replace(/^nag_/, '');
    filtColumnAll[actiView] = filtColumn;

    var x = naglowek.getBoundingClientRect().left;
    var y = naglowek.getBoundingClientRect().bottom;

    var styl = document.getElementById("okno_filtr_samochodow").style;
    styl.left = parseInt(x) + "px";
    styl.top = "0.3rem";


    // wypełnienie comboboxów 
    wypelnijComboElementy(filtColumn);
    wypelnijComboOperatory();


    // ustawienia początkowe filtra
    var nowy = false;
    if (filt[filtColumn] == undefined) {
        filt[filtColumn] = dajPustyFiltr();
        nowy = true;
    }
    var fk = filt[filtColumn];


    // początkowa wartość spójników
    dajElemPoId("radio_filtr_sam_oraz_1").checked = fk.spojnik1 == "oraz" ? true : false;
    dajElemPoId("radio_filtr_sam_oraz_2").checked = fk.spojnik2 == "oraz" ? true : false;


    // początkowa wartość pozostałych elementów filtra
    var comboOperator, comboElement, poleTekst, przyciskWprowadz;
    for (var i = 1; i < 4; i++) {

        comboOperator = dajElemPoId("combo_filtr_sam_operator_" + i);
        comboElement = dajElemPoId("combo_filtr_sam_elementy_" + i);
        poleTekst = dajElemPoId("txt_filtr_sam_elementy_" + i);
        przyciskWprowadz = dajElemPoId("prz_text_combo_" + i);

        if (nowy && i == 1)
            comboOperator.value = "rowna_sie";
        else
            comboOperator.value = fk["operat" + i];

        comboElement.value = fk["krytCombo" + i];
        poleTekst.value = fk["krytTekst" + i];

        if (fk["combo" + i])
            zamienTekstComboFunc("combobox", przyciskWprowadz);
        else
            zamienTekstComboFunc("pole_tekst", przyciskWprowadz);
    }

    // wyzerowanie ostrzeżeń o błedach

}

//==============================================================================
function refreshFiltering(background) {
	if (background == undefined){
		background = true;
	}
	
	for (var f in filt){
		var filter = filt[f];
		
		for (var i in truckDataArr){
			filtrujWiersz(filter, i);
		}
	}

    var wiersz;
    for (var i in truckDataArr) {

        wiersz = truckDataArr[i]["wiersz"];
        var znacznik = truckDataArr[i].markerIcon

        if (pokazWiersz(truckDataArr, i)) {
            wiersz.classList.remove("ukryj");
            changeTruckMarkerVisibility(znacznik, true);
        }
        else {
            wiersz.classList.add("ukryj");
            changeTruckMarkerVisibility(znacznik, false);
        }
    }

    refreshTruckMapAfterFiltering(background);
}

//------------------------------------------------------------------------------
function odkryjFiltryAllSamoch() {
	for(var filtColumn in filt){
		filt[filtColumn] = dajPustyFiltr();
	}

    ukryjFiltrSamochodow();
    refreshFiltering(false);
}

//------------------------------------------------------------------------------
function odkryjFiltrKolumnySamoch() {
    for (var i in truckDataArr)
        zapiszFiltrKolumny(truckDataArr, filtColumn, i, true)

    ukryjFiltrSamochodow();
    refreshFiltering(false);
}

//------------------------------------------------------------------------------
function ukryjPusteSamoch() {
    filtrujSamochody(true)
}
function ukryjPelneSamoch() {
    filtrujSamochody(false)
}
function filtrujSamochody(pokazPelne) {
    for (var i in truckDataArr)
        if (truckDataArr[i][filtColumn] != "")
            zapiszFiltrKolumny(truckDataArr, filtColumn, i, pokazPelne)
        else
            zapiszFiltrKolumny(truckDataArr, filtColumn, i, !pokazPelne)

    ukryjFiltrSamochodow();
    refreshFiltering(false);
}

//==============================================================================
function zamienTekstCombo(e) {
    var przycisk = e.target;
    var tryb = przycisk.dataset.tx;
    zamienTekstComboFunc(tryb, przycisk);
}

//------------------------------------------------------------------------------
function zamienTekstComboFunc(tryb, przycisk) {
    var polePokaz, poleUkryj, poleId;
    var pole = przycisk;

    // ustalenie kierunku zmiany
    var nazwa = przycisk.id;
    var nr = nazwa.substring(nazwa.length - 2);

    if (tryb === "pole_tekst") {
        przycisk.dataset.tx = "combobox";
        polePokaz = "txt_filtr_sam_elementy" + nr;
        poleUkryj = "combo_filtr_sam_elementy" + nr;
    }
    else {
        przycisk.dataset.tx = "pole_tekst";
        polePokaz = "combo_filtr_sam_elementy" + nr;
        poleUkryj = "txt_filtr_sam_elementy" + nr;
    }

    // zmiana tekstu na przycisku
    wstawOpis(przycisk);


    // zamiana miejscami pól - tekstu i combo
    for (var i = 0; i < 3; i++) {
        pole = pole.previousElementSibling;
        poleId = pole.id;

        if (poleId == undefined)
            continue;

        if (poleId.indexOf(polePokaz) > -1)
            pokazElement(poleId);

        if (poleId.indexOf(poleUkryj) > -1)
            ukryjElement(poleId);
    }

    document.getElementById(polePokaz).focus();
}

//------------------------------------------------------------------------------
function dodajElementCombo(combo, wartosc, tekst) {
    element = document.createElement("option");
    element.value = wartosc;
    element.textContent = tekst;
    combo.appendChild(element);
}

//------------------------------------------------------------------------------
function wypelnijCombo(combo, elementy, pierwszyPusty) {

    if (elementy === undefined)
        return;

    // usunięcie poprzednich elementów
    while (combo.firstChild)
        combo.removeChild(combo.firstChild)

    // pusty element na początku listy
    if (pierwszyPusty)
        dodajElementCombo(combo, '', '');

    // wczytanie nowych elementów
    if (elementy[0].constructor === Object) {

        var klucze = Object.keys(elementy[0]);
        for (var k in elementy) {
            elem = elementy[k];
            dodajElementCombo(combo, elem[klucze[0]], elem[klucze[1]]);
        }
    }

    else if (elementy[0].constructor === Array) {
        for (var k in elementy) {
            elem = elementy[k];
            dodajElementCombo(combo, elem[0], elem[1]);
        }
    }

    else {
        for (var k in elementy)
            dodajElementCombo(combo, elementy[k], elementy[k]);
    }
}

//------------------------------------------------------------------------------
function wypelnijComboElementy(filtColumn) {

    var lista = listaElementowKolumny(filtColumn);

    var combo;

    for (var i = 1; i < 4; i++) {
        combo = document.getElementById("combo_filtr_sam_elementy_" + i);

        // pusty element na początku listy w drugim i trzecim combo
        if (i > 1)
            wypelnijCombo(combo, lista, true);
        else
            wypelnijCombo(combo, lista, false);
    }
}

//------------------------------------------------------------------------------
function listaElementowKolumny(filtColumn) {
    var lista = [];
    var elementy = {};
    var lu = [];

    for (var i in truckDataArr)
        if (pokazWiersz(truckDataArr, i, filtColumn))
            lista.push(truckDataArr[i][filtColumn]);

    lista = lista.sort();

    for (var j in lista) {
        if (!elementy.hasOwnProperty(lista[j])) {
            lu[lu.length] = lista[j];
            elementy[lista[j]] = 1;
        }
    }
    return lu;
}

//------------------------------------------------------------------------------
function wypelnijComboOperatory() {

    var operatory = [
        "rowna_sie",
        "nie_rowna_sie",
        "zawiera",
        "nie_zawiera",
        "zaczyna_sie",
        "konczy_sie",
        "mniejszy_niz",
        "wiekszy_niz",
        "mniejszy_lub_rowny",
        "wiekszy_lub_rowny"
    ];

    var combo;
    for (var i = 1; i < 4; i++) {
        combo = document.getElementById("combo_filtr_sam_operator_" + i);
        wypelnijCombo(combo, operatory, true)
    }
}

//==============================================================================
//------------------------------------------------------------------------------
function filtruj() {

    var filtr = dajPustyFiltr();

    // operatory i kryteria
    var comboOperat, comboKryt, poleTx;
    for (var i = 1; i < 4; i++) {

        comboOperat = dajElemPoId("combo_filtr_sam_operator_" + i);
        comboKryt = dajElemPoId("combo_filtr_sam_elementy_" + i);
        poleTx = dajElemPoId("txt_filtr_sam_elementy_" + i);

        filtr["operat" + i] = comboOperat.value;
        filtr["krytCombo" + i] = comboKryt.value;
        filtr["krytTekst" + i] = poleTx.value;
        if (comboKryt.classList != undefined && comboKryt.classList.contains("ukryj"))
            filtr["combo" + i] = false;
    }

    // spojniki
    for (var i = 1; i < 3; i++)
        if (document.getElementById("radio_filtr_sam_lub_" + i).checked)
            filtr["spojnik" + i] = "lub";

    // zapamiętanie ustawień tego filtra
    filt[filtColumn] = filtr;

    ukryjFiltrSamochodow();
    refreshFiltering(filtr, false);
}

//------------------------------------------------------------------------------
function filtrujWiersz(filtr, i) {

    var wart = truckDataArr[i][filtColumn].toLowerCase();
    var pokaz;

    var kryteria = {
        1: true,
        2: true,
        3: true
    }
    var operator, kryterium, pozKryterium;

    // sprawdzenie czy wiersz spełnia każde kryterium osobno
    for (var k = 1; k < 4; k++) {

        operator = filtr["operat" + k];

        if (operator == "") {
            kryteria[k] = true;
        }
        else {

            if (filtr["combo" + k])
                kryterium = filtr["krytCombo" + k].toLowerCase();
            else
                kryterium = filtr["krytTekst" + k].toLowerCase();

            pozKryterium = wart.indexOf(kryterium);

            switch (operator) {
                case "rowna_sie":
                {
                    kryteria[k] = wart == kryterium;
                    break;
                }
                case "nie_rowna_sie":
                {
                    kryteria[k] = wart != kryterium;
                    break;
                }
                case "zawiera":
                {
                    kryteria[k] = pozKryterium > -1;
                    break;
                }
                case "nie_zawiera":
                {
                    kryteria[k] = pozKryterium == -1;
                    break;
                }
                case "zaczyna_sie":
                {
                    kryteria[k] = pozKryterium == 0;
                    break;
                }
                case "konczy_sie":
                {
                    kryteria[k] = pozKryterium == wart.length - kryterium.length;
                    break;
                }
                case "mniejszy_niz":
                {
                    kryteria[k] = wart < kryterium;
                    break;
                }
                case "wiekszy_niz":
                {
                    kryteria[k] = wart > kryterium;
                    break;
                }
                case "mniejszy_lub_rowny":
                {
                    kryteria[k] = wart <= kryterium;
                    break;
                }
                case "wiekszy_lub_rowny":
                {
                    kryteria[k] = wart >= kryterium;
                    break;
                }
            }
        }
    }

    // połączenie kryteriów spójnikami
    switch (filtr["spojnik1"] + "-" + filtr["spojnik2"]) {
        case "oraz-oraz":
        {
            pokaz = kryteria["1"] && kryteria["2"] && kryteria["3"];
            break;
        }
        case "oraz-lub":
        {
            pokaz = kryteria["1"] && kryteria["2"] || kryteria["3"];
            break;
        }
        case "lub-oraz":
        {
            pokaz = kryteria["1"] || kryteria["2"] && kryteria["3"];
            break;
        }
        case "lub-lub":
        {
            pokaz = kryteria["1"] || kryteria["2"] || kryteria["3"];
            break;
        }
    }

    // zapisanie wyniku dla srawdzowego wiersza tablicy danych
    zapiszFiltrKolumny(truckDataArr, filtColumn, i, pokaz);
}

//------------------------------------------------------------------------------
// zapisuje filtr każdej kolumny na osobnej pozycji stringu 'filtry' w tablicy 'truckDataArr'
// to pozwala na nakładanie wielu filtrów bez dodawania pola do tablicy dla każdego z nich
function zapiszFiltrKolumny(tablica, filtColumn, i, pokaz) {

    var stanFiltrow = truckDataArr[i]["filtry"];

    if (stanFiltrow == undefined)
        stanFiltrow = "1111111111111";

    var poz = dajIndeksKolumny(tablica, filtColumn);
    stanFiltrow = zmienStanFiltra(stanFiltrow, pokaz, poz);

    truckDataArr[i]["filtry"] = stanFiltrow;
}

//------------------------------------------------------------------------------
function zmienStanFiltra(stanFiltrow, pokaz, poz) {
    return stanFiltrow.substring(0, poz) +
            (pokaz | 0).toString() +
            stanFiltrow.substring(poz + 1);
}

//------------------------------------------------------------------------------
function dajIndeksKolumny(tablica, filtColumn) {
    var poz;
    switch (tablica) {
        case truckDataArr:
        {
            poz = filtListColumns;
            break;
        }
    }
    return poz[filtColumn];
}

//------------------------------------------------------------------------------
// Sprawdza czy w stringu 'filtry' tego wiersza tablicy znajduje się choć jedno zero;
// zero oznacza, że filtr którejś z kolumn wykluczył wyświetlenie tego wiersza.
function pokazWiersz(tablica, i, pominKolumne) {
    var stanFiltrow = tablica[i]["filtry"];

    // jeszcze nie filtrowano listy
    if (stanFiltrow == undefined)
        return true;

    // pobranie wiersza, którego filtr ma NIE wpływać na wynik (dla tworzenia list do comboboxów)
    else if (pominKolumne != undefined) {
        var poz = dajIndeksKolumny(tablica, pominKolumne);
        stanFiltrow = zmienStanFiltra(stanFiltrow, true, poz);
    }

    // czy wiersz jest wykluczony z wyświetlania
    return stanFiltrow.indexOf("0") == -1;
}
