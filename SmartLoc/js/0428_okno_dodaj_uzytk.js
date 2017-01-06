var daneGrupy = [];
var daneKontrah = [];
var polaWypeln;
var formOk;

//------------------------------------------------------------------------------
function ustawDodajuzytk() {
    $('#form_nowy_uzytk input, #form_nowy_uzytk select').each(function () {
        sluchZmiana($(this));
    });
}

//------------------------------------------------------------------------------
function initDodajUzytk() {
    $("#form_nowy_uzytk .pole_tekst").each(function () {
        $(this).val('');
        $(this).attr('oldValue', '');
        $(this).addClass('alarm');
    });

    dajGrupy()
    wypelnijCombo(dajElemPoId('grupa'), daneGrupy, true);

    dajKontrahentow();
    wypelnijCombo(dajElemPoId('firma'), daneKontrah, true);

    $('#form_zapomnialem').hide();
    $('#prz_login').hide();
    $('#prz_nowy_uzytk_zapisz').show();
    $('#prz_nowy_uzytk_anuluj').show();
}

//------------------------------------------------------------------------------
function zapiszNowyUzytk() {

    var komunikat = '';
    komunikat = tworzKomunikat(komunikat, pustePola());
    komunikat = tworzKomunikat(komunikat, bladEmail());
    komunikat = tworzKomunikat(komunikat, silaHasla());
    komunikat = tworzKomunikat(komunikat, powtHaslo());

    if (komunikat != '')
        dialog(komunikat, 30, 50);
    else {
        ukryjDodajUzytkownika();
        zapiszUzytk();
    }
}

//------------------------------------------------------------------------------
function pustePola() {
    polaWypeln = true;

    $('#form_nowy_uzytk input, #form_nowy_uzytk select').each(function () {
        czyPuste($(this));
    });

    var pustePola = '';
    if (!polaWypeln)
        pustePola = tworzKomunikat(pustePola, slownik['dodaj_uzytk_puste_pola']);

    return pustePola;
}

//------------------------------------------------------------------------------
function bladEmail() {
    var email = $('#mail');
    var adr = email.val();

    var bladMail = '';
    if (adr === '')
        bladMail = '';

    else {
        var at = adr.indexOf("@");
        var kropka = adr.lastIndexOf(".");

        if (at < 1 || kropka < at + 2 || kropka + 2 >= adr.length) {
            email.addClass('alarm');
            bladMail = tworzKomunikat(bladMail, slownik['blad_email'], '');
        }
    }

    $('#blad_email').html(bladMail);

    return bladMail;
}

//------------------------------------------------------------------------------
function silaHasla() {
    slabeHaslo = '';

    var hasloNowe = $('#haslo').val();
    var znakiSpec = '~!@#$%^&*=+|?,.';

    if (hasloNowe != '') {
        if (hasloNowe.search(/[~!@#$%^&*=+|?,.]/) === -1)
            slabeHaslo = tworzKomunikat(slabeHaslo, slownik['brak_znakow_spec'] + znakiSpec);
        if (hasloNowe.search(/[0-9]/) === -1)
            slabeHaslo = tworzKomunikat(slabeHaslo, slownik['brak_cyfr']);
        if (hasloNowe.search(/[a-zA-Z]/) === -1)
            slabeHaslo = tworzKomunikat(slabeHaslo, slownik['brak_liter']);
        if (hasloNowe.length < 6)
            slabeHaslo = tworzKomunikat(slabeHaslo, slownik['malo_znakow']);
    }

    $('#blad_haslo_nowe').html(slabeHaslo);

    return slabeHaslo;
}

//------------------------------------------------------------------------------
function powtHaslo() {
    var inneHaslo = '';
    var hasloPowt = $('#powtorz_haslo').val();
    
    if (hasloPowt !== '' && hasloPowt !== $('#haslo').val())
        inneHaslo = slownik['blad_powt_hasla'];

    $('#blad_haslo_nowe').html(tworzKomunikat(slabeHaslo, inneHaslo));

    return inneHaslo;
}

//------------------------------------------------------------------------------
function tworzKomunikat(komunikat, tekst) {
    if (komunikat == '')
        komunikat = tekst;
    else
        komunikat = komunikat + '<br>' + tekst;

    return komunikat;
}

//------------------------------------------------------------------------------
function czyPuste(pole) {
    if ($(pole).val() === undefined || $(pole).val() === '') {
        polaWypeln = false;
        $(pole).addClass('alarm');
    }
    else {
        $(pole).removeClass('alarm');
    }
}

//------------------------------------------------------------------------------
function sluchZmiana(p) {

    var sprawdz = {
        mail: bladEmail,
        haslo: silaHasla,
        powtorz_haslo: powtHaslo
    };

    var id = $(p[0]).attr('id');

    $(p)[0].setAttribute('oldValue', '');

    $(p).on('change keyup paste mouseup', function () {
        var wartosc = $(p).val();

        if (p.attr('oldValue') != wartosc) {
            p.attr('oldValue', wartosc);
            if (sprawdz.hasOwnProperty(id))
                sprawdz[id]();
        }

        czyPuste(p);
    });
}