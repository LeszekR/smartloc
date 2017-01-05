function logowanieInit() {
    var akcje_przyc_log = [
        ["prz_zapomnialem", pokazZapomnialem],
        ["prz_nowe_haslo_anuluj", ukryjZapomnialem]
    ];
    akcje_przyc_log.forEach(function (p) {
        $("#" + p[0]).click(p[1]);
    });

    $('#form_zapomnialem').hide();
    $('#prz_nowy_uzytk_anuluj').hide();
}

//------------------------------------------------------------------------------
function pokazZapomnialem() {
    $('#form_zapomnialem').show();
    pokazUkryjZapomnialem(1);
}

//------------------------------------------------------------------------------
function ukryjZapomnialem() {
    $('#form_zapomnialem').hide();
    pokazUkryjZapomnialem(-1);
}

//------------------------------------------------------------------------------
function pokazUkryjZapomnialem(pokaz) {
    var okno = $('#prz_zapomnialem').closest('.okno')[0];
    var top = $(okno).position().top;
    var wys = $(okno).height();
    var rem = parseInt(window.getComputedStyle(okno)['fontSize']);

    top -= (3.5 * rem) * pokaz;
    wys += (6 * rem) * pokaz;

    $(okno).css({
        "top": top + "px",
        "height": wys + "px"
    });

    var top = $(okno).position().top;
    var wys = $(okno).height();
}

//------------------------------------------------------------------------------
function ustawDodajUzytk() {
    $('#form_logowanie').attr('action', '../php/0015_zapisz_uzytkownika.php');
    $('#form_zapomnialem').hide();
    $('#prz_nowy_uzytk_anuluj').show();
}
}