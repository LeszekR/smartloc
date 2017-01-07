function ObslugaPola(pole, poleMsg, niepuste, funkcZmiana) {
    this.pole = pole;
    this.poleMsg = poleMsg;
    this.niepuste = niepuste;
    this.funkcZmiana = funkcZmiana;

    this.oldValue = '';
    this.oldKomunikat = '';

    var tt = this;

    $(this.pole).on('change keyup mouseup paste', function () {
        var wart = $(tt.pole).val();

        if (wart === '') {
            if (tt.niepuste)
                $(tt.pole).addClass('alarm');
        }
        else if (wart != tt.oldValue)

        if (tt.funkcZmiana === undefined) {
                $(tt.pole).removeClass('alarm');
            }
            else {

                tt.oldValue = wart;
                var kom = tt.funkcZmiana(wart);

                if (tt.oldKomunikat != kom) {
                    if (kom === '')
                        $(tt.pole).removeClass('alarm');
                    else
                        $(tt.pole).addClass('alarm');

                    var nowyMsg = $(tt.poleMsg).html();
                    nowyMsg = nowyMsg.replace(tt.oldKomunikat, kom);
                    $(tt.poleMsg).html(nowyMsg);
                    tt.oldKomunikat = kom;
                }
            }
    }
    );
}

//------------------------------------------------------------------------------
function sprSilaHasla(haslo) {
    var znakiSpec = '~!@#$%^&*=+|?,.';
    var komunikat = '';

    if (haslo != '') {
        if (haslo.search(/[~!@#$%^&*=+|?,.]/) === -1)
            komunikat = twKomunikat(komunikat, slownik['brak_znakow_spec'] + znakiSpec);
        if (haslo.search(/[0-9]/) === -1)
            komunikat = twKomunikat(komunikat, slownik['brak_cyfr']);
        if (haslo.search(/[a-zA-Z]/) === -1)
            komunikat = twKomunikat(komunikat, slownik['brak_liter']);
        if (haslo.length < 6)
            komunikat = twKomunikat(komunikat, slownik['malo_znakow']);
    }

    return komunikat;
}

//------------------------------------------------------------------------------
function twKomunikat(komunikat, tekst) {
    if (komunikat == '')
        komunikat = tekst;
    else
        komunikat = komunikat + '<br>' + tekst;

    return komunikat;
}
