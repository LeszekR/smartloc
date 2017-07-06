var daneGrupy = [];
var daneKontrah = [];
var formOk;

var pokaz = [
    'prz_nowy_uzytk_zapisz',
    'prz_nowy_uzytk_anuluj'
];

var ukryj = [
    'form_zapomnialem',
    'prz_login'
];

var nowyUzytk = [
    'div_nowy_uzytk',
    'tytul_nowy_uzytk'
];

var zmienHaslo = [
    'tytul_zmien_haslo'
];


//------------------------------------------------------------------------------
function initZmienHaslo() {
    $("#form_nowy_uzytk .pole_tekst").each(function () {
        this.Obsluga.wyczysc();
    });
    $("#form_nowy_uzytk .blad_logowania").each(function () {
        $(this).html('');
    });
    $("#form_nowy_uzytk #div_nowy_uzytk .pole_tekst").each(function () {
        $(this).removeClass('wymagane');
    });

    pokazElementy(pokaz);
    ukryjElementy(ukryj);
    
    pokazElementy(zmienHaslo);
    ukryjElementy(nowyUzytk);

    $("#okno_dodaj_uzytk").height('20.7rem');
    $("#form_nowy_uzytk").height('16.5rem');
    $('#okno_dodaj_uzytk').css('top', '6rem');
}

//------------------------------------------------------------------------------
function initDodajUzytk() {
    $("#form_nowy_uzytk .pole_tekst").each(function () {
        this.Obsluga.wyczysc();
    });
    $("#form_nowy_uzytk .blad_logowania").each(function () {
        $(this).html('');
    });
    $("#form_nowy_uzytk #div_nowy_uzytk .pole_tekst").each(function () {
        $(this).addClass('wymagane');
    });

    dajGrupy();
    wypelnijCombo(dajElemPoId('grupa'), daneGrupy, true);

    dajKontrahentow();
    wypelnijCombo(dajElemPoId('firma'), daneKontrah, true);

    pokazElementy(pokaz);
    ukryjElementy(ukryj);
    
    ukryjElementy(zmienHaslo);
    pokazElementy(nowyUzytk);

    $("#okno_dodaj_uzytk").height('32rem');
    $("#form_nowy_uzytk").height('27.8rem');
    $('#okno_dodaj_uzytk').css('top', '1.5rem');
}

//------------------------------------------------------------------------------
function zapiszNowyUzytk() {

    var komunikat = '';

    // sprawdzenie czy pola są wypełnione
    polaWypeln = true;
    $('#form_nowy_uzytk .wymagane').each(function () {
        if ($(this).val() === undefined || $(this).val() === '')
            polaWypeln = false;
    });
    if (!polaWypeln)
        komunikat = slownik['puste_pola'];

    // odczytanie komunikatu błędu każdego pola
    $("#form_nowy_uzytk .wymagane").each(function () {
        komunikat = tworzKomunikat(komunikat, this.Obsluga.komunikat);
    });

    // okno błędu lub zapisanie użytkownika
    if (komunikat !== '')
        dialog(komunikat, 30, 50);
    else {
        ukryjDodajUzytkownika();
        zapiszUzytk();
    }
}

