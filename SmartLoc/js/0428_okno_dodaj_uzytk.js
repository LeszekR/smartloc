var daneGrupy = [];
var daneKontrah = [];
var formOk;

//------------------------------------------------------------------------------
function initDodajUzytk() {
    $("#form_nowy_uzytk .pole_tekst").each(function () {
        $(this).val('');
    });
    $("#form_nowy_uzytk .blad_logowania").each(function () {
        $(this).html('');
    });


    dajGrupy();
    wypelnijCombo(dajElemPoId('grupa'), daneGrupy, true);

    dajKontrahentow();
    wypelnijCombo(dajElemPoId('firma'), daneKontrah, true);

    new PoleTekstNiepuste('grupa');
    new PoleTekstNiepuste('firma');

    new PoleTekstNiepuste('imie');
    new PoleTekstNiepuste('nazwisko');
    new PoleEmail('mail', 'blad_email');
    
    new PoleTekstNiepuste('login');
    new PoleHaslo('haslo', 'powtorz_haslo', 'blad_haslo_nowe');
    new PoleHasloPowt('powtorz_haslo', 'blad_haslo_nowe');
    
    new PoleLogowania('log_login', 'blad_hasla');
    new PoleLogowania('log_haslo', 'blad_hasla');

    $('#form_zapomnialem').hide();
    $('#prz_login').hide();
    $('#prz_nowy_uzytk_zapisz').show();
    $('#prz_nowy_uzytk_anuluj').show();
}

//------------------------------------------------------------------------------
function zapiszNowyUzytk() {

    var komunikat = '';

    // sprawdzenie czy pola są wypełnione
    polaWypeln = true;
    $('#form_nowy_uzytk .pole_tekst').each(function () {
        if ($(this).val() === undefined || $(this).val() === '')
            polaWypeln = false;
    });
    if (!polaWypeln)
        komunikat = slownik['dodaj_uzytk_puste_pola'];

    // odczytanie komunikatu błędu każdego pola
    $("#form_nowy_uzytk .pole_tekst").each(function () {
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

//------------------------------------------------------------------------------
function pustePola() {
    polaWypeln = true;

    $('#form_nowy_uzytk .pole_tekst').each(function () {
        czyPuste($(this));
    });

    var pustePola = '';
    if (!polaWypeln)
        pustePola = tworzKomunikat(pustePola, slownik['dodaj_uzytk_puste_pola']);

    return pustePola;
}
