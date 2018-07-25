var daneKlienci = [];
var danePrzewozn = [];
var daneKierowcy = [];
var daneSamoch = [];
var daneNaczepy = [];
var daneSpedyt = [];



//==============================================================================
function initOrdersClosed() {

    var jedn = parseFloat(getComputedStyle(dajElemPoId('okno_zlec_zamkn')).fontSize);
    var x = (document.body.clientWidth - 26 * jedn) / 2;
    var y = (document.body.clientHeight - wys_zlec_zamkn * jedn - 2 * jedn) / 2;

    $('#okno_zlec_zamkn').css({
        width: "25rem",
        height: wys_zlec_zamkn + "rem",
        position: 'fixed',
        left: x + "px",
        top: y + "px",
        padding: jedn + "px",
        overflow: 'hidden'
    });

    validOrdClosed();
    
    fillOrdClosedCombos();
}

////------------------------------------------------------------------------------
//function addValidOrdClosed() {
//    $('#form_zlec_zamkn .pole_tekst').on('change keyup mouseup paste', validOrdClosed);
//}

//------------------------------------------------------------------------------
function validOrdClosed() {
    var puste = true;

    // checking whether all fields are empty
    $('#form_zlec_zamkn .pole_tekst').each(function () {
        if ($(this).val() !== null && $(this).val() !== "") {
            puste = false;
            return;
        }
    })

    // enabling all fields
    if (puste) {
        switchOnAll();
        return;
    }
    $('#form_zlec_zamkn .pole_tekst').removeClass('alarm');


    var nrNasz = $('#zlec_zamkn_nr_nasz').val();
    var nrKlienta = $('#zlec_zamkn_nr_klienta').val();

    // selected: our order
    if (nrNasz !== null && nrNasz !== '') {
        switchOff('zlec_zamkn_nr_nasz', false);
        if ($('#zlec_zamkn_nr_nasz').val().length > 1) {
            $('#zlec_zamkn_nr_nasz').removeClass('alarm');
            $('#blad_zlec_zamkn_nr').html('');
        }
        else {
            $('#zlec_zamkn_nr_nasz').addClass('alarm');
            $('#blad_zlec_zamkn_nr').html(slownik['zlec_zamkn_blad_nr_nasz']);
        }
        return;
    }

    // selected: customer's order
    if (nrKlienta !== null && nrKlienta !== '') {
        switchOff('zlec_zamkn_nr_klienta', false);
        return;
    }


    // selected: period of time 
    switchOff('zlec_zamkn_nr_nasz,zlec_zamkn_nr_klienta', true);


    // checking whether dates are ...
    var startDate = $('#zlec_zamkn_od').val();
    var endDate = $('#zlec_zamkn_do').val();
    var dateErr;

    //... not both either filled or empty 
    if (!(startDate === '' && endDate === '' || startDate !== '' && endDate !== '')) {
        dateErr = slownik['zlec_zamkn_brak_daty'];
        if (startDate === '') {
            $('#zlec_zamkn_od').addClass('alarm');
            $('#zlec_zamkn_do').removeClass('alarm');
        }
        else {
            $('#zlec_zamkn_od').removeClass('alarm');
            $('#zlec_zamkn_do').addClass('alarm');
        }
    }

    //... not chronologically correct
    else if (startDate !== '' && startDate >= endDate) {
        dateErr = slownik['zlec_zamkn_blad_chronol'];
        $('#zlec_zamkn_od,#zlec_zamkn_do').addClass('alarm');
    }

    //... ok
    else {
        dateErr = '';
        $('#zlec_zamkn_od,#zlec_zamkn_do').removeClass('alarm');
    }

    $('#blad_zlec_zamkn_okres').html(dateErr);
}

//------------------------------------------------------------------------------
function switchOff(specialFields, specialOff) {
    var special = specialFields.split(',');
    var off;

    $('#form_zlec_zamkn .pole_tekst').each(function () {

        off = !specialOff;

        check: for (var i = 0; i < special.length; i++) {
            if ($(this).attr('id') === special[i]) {
                off = specialOff;
                break check;
            }

            if (off) {
                $(this).attr('disabled', 'true');
                $('#' + $(this).attr('id') + '_lab').addClass('off');
            }
        }
    });
}

//------------------------------------------------------------------------------
function switchOnAll() {
    $('#form_zlec_zamkn .pole_tekst').each(function () {
        $(this).removeAttr('disabled');
        $(this).addClass('alarm');
    });
    $('#form_zlec_zamkn .form_opis_pola').removeClass('off');
    $('#form_zlec_zamkn .blad_form').html('');
}

//------------------------------------------------------------------------------
function fillOrdClosedCombos() {
    dajComboZlecZamkn();
    wypelnijCombo(dajElemPoId('zlec_zamkn_klient'), daneKlienci, true);
    wypelnijCombo(dajElemPoId('zlec_zamkn_przewoznik'), danePrzewozn, true);
    wypelnijCombo(dajElemPoId('zlec_zamkn_kierowca'), daneKierowcy, true);
    wypelnijCombo(dajElemPoId('zlec_zamkn_samochod'), daneSamoch, true);
    wypelnijCombo(dajElemPoId('zlec_zamkn_naczepa'), daneNaczepy, true);
    wypelnijCombo(dajElemPoId('zlec_zamkn_spedytor'), daneSpedyt, true);    
}