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

    if (tryb == "pole_tekst") {
        przycisk.dataset.tx = "combobox";
        polePokaz = "txt_filtr_sam_elementy" + nr;
        poleUkryj = "combo_filtr_sam_elementy" + nr;
    } else {
        przycisk.dataset.tx = "pole_tekst";
        polePokaz = "combo_filtr_sam_elementy" + nr;
        poleUkryj = "txt_filtr_sam_elementy" + nr;
    }

    // zmiana tekstu na przycisku
    wstawOpis(przycisk);
//    document.getElementById(polePokaz).focus();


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
}

//------------------------------------------------------------------------------
function ukryjFiltrSamochodow() {
    ukryjElement("szyba_filtr_samochodow");
}

//------------------------------------------------------------------------------
function pokazFiltrSamochodow() {

    // ustawienie okna filtra względem nagłówka, który je wywołuje
    var naglowek = dajNaglowek(dajEventPrawejMyszy());
    var kolumna = naglowek.id

    var x = naglowek.getBoundingClientRect().left;
    var y = naglowek.getBoundingClientRect().bottom;

    var styl = document.getElementById("okno_filtr_samochodow").style;
    styl.left = parseInt(x) + "px";
    styl.top = parseInt(y) + 10 + "px";

    // wypełnienie comboboxów 
    wypelnijComboElementy(kolumna);
    wypelnijComboOperatory();

    // domyślna wartość spójników
    document.getElementById("radio_filtr_sam_1_oraz").checked = true;
    document.getElementById("radio_filtr_sam_2_oraz").checked = true;

    // przestawienie wszystkich combo w tryb listy
    var przycisk;
    for (var i = 1; i < 4; i++) {
        przycisk = document.getElementById("prz_text_combo_" + i);
        zamienTekstComboFunc("combobox", przycisk);
    }

    // wyzerowanie ostrzeżeń o błedach

    // wyświetlenie okna
    pokazElement("szyba_filtr_samochodow");
}

//------------------------------------------------------------------------------
function listaElementowKolumny(kolumna) {
    kolumna = kolumna.replace(/^td_/, '');

    var lista = [];
    var elementy = {};
    var lu = [];

    for (var i in dane_sam)
        lista.push(dane_sam[i][kolumna]);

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
function dodajElementCombo(combo, wartosc, tekst) {
    element = document.createElement("option");
    element.value = wartosc;
    element.textContent = tekst;
    combo.appendChild(element);
}

//------------------------------------------------------------------------------
function wypelnijComboElementy(naglowek) {
    var lista = listaElementowKolumny(naglowek);

    var combo, comboLista, elem;

    for (var i = 1; i < 4; i++) {
        combo = document.getElementById("combo_filtr_sam_elementy_" + i);

        // usunięcie poprzednich elementów
        while (combo.firstChild)
            combo.removeChild(combo.firstChild)

        // pusty element na początku listy w drugim i trzecim combo
        if (i > 1)
            lista.unshift("");

        // wczytanie nowych elementów
        for (var k in lista) {
            elem = lista[k];
            dodajElementCombo(combo, elem, elem);
        }
    }
}

//------------------------------------------------------------------------------
function wypelnijComboOperatory() {

    var operatory = [
        "zawiera",
        "nie_zawiera",
        "rowna_sie",
        "nie_rowna_sie",
        "zaczyna_sie",
        "konczy_sie",
        "mniejszy_niz",
        "wiekszy_niz"
    ];

    var combo;
    for (var i = 1; i < 4; i++) {
        combo = document.getElementById("combo_filtr_sam_operator_" + i);

        if (combo.options.length == 0)
            for (var j in operatory)
                dodajElementCombo(combo, operatory[j], slownik[operatory[j]]);
    }
}