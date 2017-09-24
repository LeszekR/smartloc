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
    'tytul_nowy_uzytk',
    'tytul_autentyk'
];

var zmienHaslo = [
    'tytul_zmien_haslo'
];


//------------------------------------------------------------------------------
function zamienLoginyMiejscami(dodajUzytkownika) {

    var formNowyUzytk = dajElemPoId("form_nowy_uzytk");
    var div_nowy_login = dajElemPoId("div_nowy_login");
    var tytul_autentyk = dajElemPoId("tytul_autentyk");
    var div_login = dajElemPoId("div_login");
    var div_log_przyc = dajElemPoId("div_log_przyc");

    div_nowy_login = formNowyUzytk.removeChild(div_nowy_login);
    tytul_autentyk = formNowyUzytk.removeChild(tytul_autentyk);
    div_login = formNowyUzytk.removeChild(div_login);
    div_log_przyc = formNowyUzytk.removeChild(div_log_przyc);

    if (dodajUzytkownika) {
        formNowyUzytk.appendChild(div_nowy_login);
        formNowyUzytk.appendChild(tytul_autentyk);
        formNowyUzytk.appendChild(div_login);
        formNowyUzytk.appendChild(div_log_przyc);
    }
    else {
        formNowyUzytk.appendChild(tytul_autentyk);
        formNowyUzytk.appendChild(div_login);
        formNowyUzytk.appendChild(div_nowy_login);
        formNowyUzytk.appendChild(div_log_przyc);
    }
}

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

    zamienLoginyMiejscami(false);

    pokazElementy(pokaz);
    ukryjElementy(ukryj);

    pokazElementy(zmienHaslo);
    ukryjElementy(nowyUzytk);

    $("#okno_dodaj_uzytk").height('20.7rem');
    $("#form_nowy_uzytk").height('16.5rem');
//    $('#okno_dodaj_uzytk').css('top', '6rem');

    // red colour of error msg field
    colorPasswInfo(true);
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

    zamienLoginyMiejscami(true);

    dajGrupy();
    wypelnijCombo(dajElemPoId('grupa'), daneGrupy, true);

    dajKontrahentow();
    wypelnijCombo(dajElemPoId('firma'), daneKontrah, true);

    pokazElementy(pokaz);
    ukryjElementy(ukryj);

    ukryjElementy(zmienHaslo);
    pokazElementy(nowyUzytk);

    $("#okno_dodaj_uzytk").height('34.5rem');
    $("#form_nowy_uzytk").height('29.8rem');
//    $('#okno_dodaj_uzytk').css('top', '1.0rem');

    // red colour of error msg field
    colorPasswInfo(true);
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
        dialog(komunikat, centruj, {type: 'ok'}, 30, 50);
    else
        zapiszUzytk();
}

