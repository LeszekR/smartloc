function logowanieInit() {
    var akcje_przyc_log = [
        ["prz_login", zaloguj],
        ["prz_zapomnialem", pokazZapomnialem],
        ["prz_nowe_haslo_anuluj", ukryjZapomnialem],
        ["prz_nowe_haslo_ok", noweHaslo]
    ];
//    akcje_przyc_log.forEach(function (p) {
//        $("#" + p[0]).click(p[1]);
//    });
    for (var i = 0; i < akcje_przyc_log.length; i++) {
        var p = akcje_przyc_log[i];
        $("#" + p[0]).click(p[1]);
    }

    new PoleLogowania('log_login', 'blad_hasla');
    new PoleLogowania('log_haslo', 'blad_hasla');

    $('#form_zapomnialem').hide();
    $('#prz_nowy_uzytk_zapisz').hide();
    $('#prz_nowy_uzytk_anuluj').hide();

//    var sl = $('#blad_log_tekst').html();
    slownik = JSON.parse($('#blad_log_tekst').html());

    dodajEnter('form_logowanie', 'prz_login');
    $('#log_login').focus();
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

    top -= (2 * rem) * pokaz;
    wys += (6 * rem) * pokaz;

    $(okno).css({
        "top": top + "px",
        "height": wys + "px"
    });

    var top = $(okno).position().top;
    var wys = $(okno).height();
}

//------------------------------------------------------------------------------
function pobierzStrone(strona) {
    document.open("text/html", 'replace');
    document.write(strona);
    document.close();
}

//------------------------------------------------------------------------------
function bladLogowania() {
    $('#blad_hasla').html(slownik["blad_logowania"]);
}

//------------------------------------------------------------------------------
function zaloguj() {

    if (pustePola('form_logowanie', 'blad_hasla')) {

        var login = $('#log_login').val();
        var haslo = $('#log_haslo').val();

        var ajax = $.ajax({
            method: 'POST',
            url: '../php/log_in/log_in.php',
            data: {log_login: login, log_haslo: haslo}
        });

        ajax.done(pobierzStrone);
        ajax.fail(bladLogowania);
    }
}

//------------------------------------------------------------------------------
function dodajEnter(formularz, przycisk) {
    $('#' + formularz).keydown(function (event) {
        var keyCode = (event.keyCode ? event.keyCode : event.which);
        if (keyCode == 13) {
            $('#' + przycisk).trigger('click');
            return false;
        }
    });
}

//------------------------------------------------------------------------------
function noweHaslo() {

    var login = $('#log_login').val();

    if (login === '')
        $('#blad_hasla').html(slownik["pusty_login"]);
    else
        newPassword(login);
}

//------------------------------------------------------------------------------
function newPassword(login) {
    $.ajax({
        method: 'POST',
        url: '../php/log_in/new_password.php',
        async: false,
        data: {log_login: login},
        success: newPasswOk
    }).fail(newPasswError);
}

//------------------------------------------------------------------------------
function newPasswError(jqXHR, textStatus, errorThrown) {
    $('#blad_hasla').html(jqXHR);
    colorPasswInfo(true);
}

//------------------------------------------------------------------------------
function newPasswOk(jqXHR, textStatus, errorThrown) {
    $('#blad_hasla').html(jqXHR);
    colorPasswInfo(false);
    ukryjZapomnialem();
}

//------------------------------------------------------------------------------
function colorPasswInfo(alarm) {
    var infoField = $('#blad_hasla');
    if (alarm === true) {
        $(infoField).addClass('fontAlarm');
        $(infoField).removeClass('fontOk');
    }
    else {
        $(infoField).removeClass('fontAlarm');
        $(infoField).addClass('fontOk');

    }

}
