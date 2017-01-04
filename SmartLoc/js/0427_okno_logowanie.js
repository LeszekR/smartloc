function logowanieInit() {
    var akcje_przyc_log = [
        ["prz_zapomnialem", pokazZapomnialem],
        ["prz_nowe_haslo_anuluj", ukryjZapomnialem]
    ];
    akcje_przyc_log.forEach(function (p) {
        $("#" + p[0]).click(p[1]);
    });

    ukryjElementy(['#form_zapomnialem',
                    '#powtorz_haslo',
                    '#log_mail',
                    '#blad_email',
                    '#prz_nowy_uzytk_anuluj']);

    $('#szyba_logowanie').removeClass('ukryj');
}

//------------------------------------------------------------------------------
function pokazZapomnialem() {
    pokazElementy(['#prz_zapomnialem', '#form_zapomnialem']);
    $('#form_zapomnialem').attr('action', '../php/0010_logowanie.php');
    $('#okno_logowanie').css({
        "top": "18%",
        "height": "22rem"
    });
}

//------------------------------------------------------------------------------
function ukryjZapomnialem() {
    $('#form_zapomnialem').hide();
    $('#okno_logowanie').css({
        "top": "27%",
        "height": "14rem"
    });
}

//------------------------------------------------------------------------------
function ustawDodajUzytk() {
    ukryjElementy(['#form_zapomnialem', '#prz_zapomnialem']);
    pokazElementy([ '#powtorz_haslo',
                    '#log_mail', 
                    '#blad_email', 
                    '#prz_nowy_uzytk_anuluj']);

    $('#okno_logowanie').css({
        "top": "25%",
        "height": "21rem"
    });
    $('#form_logowanie').height("18rem");
    $('#form_logowanie').attr('action', '../php/0015_zapisz_uzytkownika.php');
}

//------------------------------------------------------------------------------
function pokazElementy(elementy) {
    for (var i = 0; i < elementy.length; i++)
        $(elementy[i]).show();
}
function ukryjElementy(elementy) {
    for (var i = 0; i < elementy.length; i++)
        $(elementy[i]).hide();
}