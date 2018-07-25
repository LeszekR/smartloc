//------------------------------------------------------------------------------
function ustawAdresyWiadomosc() {

    var zalad = "", rozlad = "";

    if (currentOrderId !== undefined && currentOrderId !== '') {

        dajAdresyPelne(currentOrderId);

        dan_adr_pelne.forEach(function (miejsce) {
            if (miejsce["zal_rozl"] == "zal")
                zalad = zalad + pelnyAdres(miejsce) + "<br>";
            else
                rozlad = rozlad + pelnyAdres(miejsce) + "<br>";
        });

        zalad = zalad.substring(0, zalad.length - 4);
        rozlad = rozlad.substring(0, zalad.length - 4);
    }

    $('#wiad_zaladunek h2').html(zalad);
    $('#wiad_rozladunek h2').html(rozlad);
}

//------------------------------------------------------------------------------
function pelnyAdres(miejsce) {
    var adres =
            miejsce["kod"] + "-" +
            miejsce["kod_2"] + " " +
            miejsce["miasto"] + ", " +
            miejsce["ulica"] + " " +
            miejsce["nr_domu"] + "/" +
            miejsce["nr_lokalu"];

    return adres;
}

//------------------------------------------------------------------------------
function dajSamNrRej(element) {
    return element.closest("tr").data("dane_samochodu")["sam_nr_rej"];
}

//------------------------------------------------------------------------------
function wyslijWiadomosc() {
    wyslijWiadomoscBiura();
}
function wyslijWiadZal() {
    wyslijWiadomoscBiura('czy_zal_skonczony');
}
function wyslijWiadRozl() {
    wyslijWiadomoscBiura('czy_rozl_skonczony');
}
function wyslijWiadWlaczApk() {
    wyslijWiadomoscBiura('wlacz_apk');
}
function wyslijWiadKontakt() {
    wyslijWiadomoscBiura('skontaktuj_sie');
}
function wyslijPodajPoz() {
    wyslijWiadomoscBiura('kp');
}

//------------------------------------------------------------------------------
function wyslijWiadomoscBiura(txSkrot) {

    wczytaj(function () {
        // utworzenie tablicy adresatów
        // ... najpierw pobierani są adresaci, gdzie zaznaczono checkbox
        var samochody = '';
        var sam;
        $("#samoch_lista_body").find("input[type=checkbox]:checked").each(function () {
            sam = dajSamNrRej($(this));
            if (sam != '')
                samochody += sam + ",";
        })

        // ... jeżeli nie zaznaczono żadnego checkboxu to pobierany jest samochód wybrany klinięciem wiersza
        if (samochody === '') {
            $("#samoch_lista_body").find("tr.wybrany").each(function () {
                sam = dajSamNrRej($(this));
                if (sam != '')
                    samochody += sam + ",";
            })
        }

        // jeżeli nie znaleziono adresatów - dialog i koniec
        if (samochody === '') {
            dialog(slownik["nie_wybrano_aut"], 25, 18, true);
            return;
        }


        // tekst wiadomości
        var tx = '';
        if (txSkrot === undefined)
            tx = $("#wiad_tekst").val();


        // zgromadzenie plików wybranych do wysłania z wiadomością
        var pliki = $('#wybor_plikow');
        var pliki = $('#wybor_plikow')[0].files;


        // jeżeli nie ma nic do wysłania
        if (tx === '' && txSkrot === undefined && pliki.length === 0) {
            dialog(slownik["brak_tekstu_wiadomosci"], 30, 20, true);
            return;
        }


        // zapisanie danych w obiekcie FormData dla ajax
        var daneWyslij = new FormData();

        daneWyslij.append('samochody', samochody.substr(0, samochody.length - 1));

        if (tx !== '')
            daneWyslij.append('tekst', tx);
        else if (txSkrot !== undefined)
            daneWyslij.append('skrot', txSkrot);

        if (pliki.length > 0)
            for (var i = 0; i < pliki.length; i++)
                daneWyslij.append('plik' + i, pliki[i]);

        // wysłanie do serwera
        $.ajax(
                {
                    type: 'POST',
                    url: "../php/msg_office/office_msg.php",
                    data: daneWyslij,
                    cache: false,
                    contentType: false,
                    processData: false,
                    success: wynikZapytBazy
                });

        ukryjWiadomosc();
    });

}

//------------------------------------------------------------------------------
function showMessageText(e) {
    var dane = routeData['wiadomosci'][dajWrszDaneWiad(e)];

    var tx;
    if (dane['zlec'] === 'f')
        tx = dane['tresc'];
    else {
        dajZlecenieWyslane(dane['id_wiad']);
        tx = dane_zlec_wysl;
    }

    $('#wiad_tekst').val(tx);
    pokazWiadomosc();
}

//------------------------------------------------------------------------------
function przeslijDalej() {

}

//------------------------------------------------------------------------------
function wiadTekst() {

}
function wiadCzyZaladunek() {

}
function wiadWlaczApk() {

}
function wiadZadzwon() {

}

