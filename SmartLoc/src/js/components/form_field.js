//------------------------------------------------------------------------------
function PoleTekstZnaki(pole, znakiNiedozwolone, niepuste, poleMsg, sprawdzRowniez) {
    this.constructor(pole, niepuste, usunZleZnaki, poleMsg, sprawdzRowniez, this, znakiNiedozwolone);
}
PoleTekstZnaki.prototype = Object.create(ObslugaPola.prototype);

//------------------------------------------------------------------------------
function PoleLogowania(pole, poleMsg) {
    this.constructor(pole, true, this.ukryjBladLogowania, poleMsg);
}
PoleLogowania.prototype = Object.create(ObslugaPola.prototype);

//------------------------------------------------------------------------------
function PoleTekstNiepuste(pole) {
    this.constructor(pole, true);
}
PoleTekstNiepuste.prototype = Object.create(ObslugaPola.prototype);

//------------------------------------------------------------------------------
function PoleHaslo(pole, sprawdzRowniez, poleMsg) {
    this.constructor(pole, true, silaHasla, poleMsg, sprawdzRowniez);
}
PoleHaslo.prototype = Object.create(ObslugaPola.prototype);

//------------------------------------------------------------------------------
function PoleHasloPowt(pole, poleMsg) {
    this.constructor(pole, true, powtHaslo, poleMsg);
}
PoleHasloPowt.prototype = Object.create(ObslugaPola.prototype);

//------------------------------------------------------------------------------
function PoleEmail(pole, poleMsg) {
    this.constructor(pole, true, bladEmail, poleMsg);
}
PoleEmail.prototype = Object.create(ObslugaPola.prototype);

//------------------------------------------------------------------------------
function ObslugaPola(pole, niepuste, funkcZmiana, poleMsg, sprawdzRowniez) {

    this.pole = $('#' + pole);
    $(this.pole)[0].Obsluga = this;

    this.poleMsg = $('#' + poleMsg);
    if (poleMsg != undefined) {
        if ($(this.poleMsg)[0].ObslugaPolaMsg === undefined)
            new ObslugaPolaMsg($(this.poleMsg)[0]);
        $(this.poleMsg)[0].ObslugaPolaMsg.dodajPole(this);
    }

    this.niepuste = niepuste;
    this.funkcZmiana = funkcZmiana;

    this.sprawdzRowniez = $('#' + sprawdzRowniez);

    this.value = '';
    this.komunikat = '';
    this.enableEvents = true;

    var tt = this;
    var argsFunkcZmiana = arguments;
    var enEv = this.enableEvents;

    this.sprawdz = function () {

        if (!enEv)
            return;

        var wart = $(tt.pole).val();
        var alarm = false;

        // jeżeli nastąpiła zmiana treści pola
        if (wart !== tt.value && tt.funkcZmiana !== undefined) {
            tt.komunikat = tt.funkcZmiana(wart, argsFunkcZmiana);
            tt.value = wart;
            alarm = tt.komunikat !== undefined && tt.komunikat !== '';
        }

        // sprawdzenie czy pole nie powinno być wypełnione, a jest puste
        if ((wart === '' || wart === null) && tt.niepuste)
            alarm = true;

        // zmiana koloru pola
        if (alarm)
            $(tt.pole).addClass('alarm');
        else
            $(tt.pole).removeClass('alarm');

        // komunikat o błędach
        if (poleMsg !== undefined)
            $(tt.poleMsg)[0].ObslugaPolaMsg.wyswietl();

        // sprawdzenie błędu generowanego przez pole powiązane
        if (sprawdzRowniez !== undefined)
            $(tt.sprawdzRowniez).change();
    };

    // czyszczenie pola
    this.wyczysc = function () {
        $(this).val('');
        if (this.niepuste)
            this.sprawdz();
    }

    // ustawienie reakcji na zmiany w polu
    $(this.pole).on('change keyup mouseup paste', this.sprawdz);

    // ustawienie początkowego koloru pola
    if (niepuste)
        this.sprawdz();
}

//------------------------------------------------------------------------------
function ObslugaPolaMsg(poleMsg) {

    this.poleMsg = poleMsg;
    this.poleMsg.ObslugaPolaMsg = this;

    var pola = [];

    this.dodajPole = function (obslugaPola) {
        pola.push(obslugaPola);
    }

    this.wyswietl = function () {
        var komunikaty = '';
        var kom;
        for (var p in pola) {
            kom = pola[p].komunikat;

            if (komunikaty === '')
                komunikaty = kom;
            else
                komunikaty += '<br>' + kom;

        }
        $(this.poleMsg).html(komunikaty);
    }
}

//------------------------------------------------------------------------------
ObslugaPola.prototype.ukryjBladLogowania = function () {
    $(this.poleMsg).html('');
    return '';
}

//------------------------------------------------------------------------------
function usunZleZnaki(wart, argsFunkcZmiana) {
    var pole = argsFunkcZmiana[5].pole[0];
    var znakiNiedozwolone = argsFunkcZmiana[6];

    var regEx = new RegExp(znakiNiedozwolone, 'g');

    if (wart.search(regEx) > -1) {
        pole.enableEvents = false;
        pole.value = wart.replace(regEx, '');
        pole.enableEvents = true;
    }
}

//------------------------------------------------------------------------------
function bladEmail (email, slownikRef) {
    if (slownikRef === undefined)
        slownikRef = slownik;

    if (email !== '') {
        var at = email.indexOf("@");
        var kropka = email.lastIndexOf(".");
        if (at < 1 || kropka < at + 2 || kropka + 3 >= email.length)
            return slownikRef['blad_email'];
    }
    return '';
}
//(function () {
//    if (typeof module !== 'undefined' && module.exports)
//        exports.bladEmail = bladEmail;
//})()

//------------------------------------------------------------------------------
function silaHasla(haslo) {

    var slabeHaslo = '';
    var znakiSpec = '~!@#$%&=+|?,';

    if (haslo != '') {
        if (haslo.search(/[~!@#$%&=+|?,.]/) === -1)
            slabeHaslo = tworzKomunikat(slabeHaslo, slownik['brak_znakow_spec'] + znakiSpec);
        if (haslo.search(/[0-9]/) === -1)
            slabeHaslo = tworzKomunikat(slabeHaslo, slownik['brak_cyfr']);
        if (haslo.search(/[a-zA-Z]/) === -1)
            slabeHaslo = tworzKomunikat(slabeHaslo, slownik['brak_liter']);
        if (haslo.length < 6)
            slabeHaslo = tworzKomunikat(slabeHaslo, slownik['malo_znakow']);
    }

    return slabeHaslo;
}

//------------------------------------------------------------------------------
function powtHaslo(hasloPowt) {
    if (hasloPowt !== '' && hasloPowt !== $('#haslo').val())
        return slownik['blad_powt_hasla'];
    else
        return '';
}

//------------------------------------------------------------------------------
function pustePola(idFormularza, poleKomunikatu) {
    var komunikat = '';

    $('#' + idFormularza + ' .wymagane').each(function () {
        if ($(this).val() === undefined || $(this).val() === '') {
            komunikat = slownik['puste_pola'];
        }
    });

    // odczytanie komunikatu błędu każdego pola
    $('#' + idFormularza + " .pole_tekst").each(function () {
        if (this.Obsluga.komunikat !== undefined)
            komunikat = tworzKomunikat(komunikat, this.Obsluga.komunikat);
    });

    // okno błędu lub zapisanie użytkownika
    if (komunikat !== '') {
        if (poleKomunikatu !== undefined)
            $('#' + poleKomunikatu).html(komunikat);
        else
            dialog(komunikat, true, undefined, 30, 50);
        return false;
    }
    return true;
}

//------------------------------------------------------------------------------
function tworzKomunikat(komunikat, tekst) {
    if (komunikat === '' || komunikat === null)
        return tekst;
    else if (tekst === '' || tekst === null)
        return komunikat;
    else
        return komunikat + '<br>' + tekst;
}
