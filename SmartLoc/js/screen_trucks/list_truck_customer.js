// elementy do ukrycia lub odkrycia przy przełączaniu ekranu na różne tryby
var samoch_html = [
    "samochody", 
    "samoch_mapa",
    "prz_sam_pozycja",
//    "prz_sam_wiadomosc",
//    "prz_sam_przydz_zlec",
    "prz_sam_odswiez",
//    "samoch_mapa"
];

//var wiad_html = ["wiadom_naglowki", "wiadom_lista", "trasa_mapa",
//    "prz_wiad_akcje",
//    "prz_wiad_mapa",
//    "prz_wiad_samochody",
//    "trasa_mapa"];
//
//var zdjecie_html = ["zdjecie_tekst",
//    "prz_poprzednie",
//    "prz_powieksz",
//    "prz_zmniejsz",
//    "prz_nastepne"];
//
//var okno_wiad_html = ["okno_wiadomosc",
//    "prz_przeslij_dalej",
//    "prz_wiad_ok",
//    "prz_wiad_anuluj"];

//==============================================================================
function htmlWierszSamochod(dane, czasOdpyt) {
    
    var wiersz = dane["wiersz"];
    var newRow = $(wiersz).data("newRow");

    wstawChkb(wiersz, "wybierz");
    wstawPoleKolor(wiersz, "ost_odpyt", czasOdpyt);
//  wstawTekst(wiersz, "nr_zlec_naszego", dane["nr_zlec_naszego"]);
//  wstawTekst(wiersz, "klient", dane["klient"]);
    wstawTekst(wiersz, "nr_zlec_klienta", dane["nr_zlec_klienta"]);
//  wstawTekst(wiersz, "przewoznik", dane["przewoznik"]);
//  wstawTekst(wiersz, "kierowca", dane["kierowca"]);
    wstawTekst(wiersz, "sam_nr_rej", dane["sam_nr_rej"] + " " + dane["nacz_nr_rej"]);
    wstawTekst(wiersz, "status", dane["status"]);
    wstawPoleKolor(wiersz, "czas_dojazdu", dane["czas_dojazdu"]);
    wstawTekst(wiersz, "spedytorzy", dane["spedytorzy"]);
    wstawPoleKolor(wiersz, "nowa_wiadom", "");
    wstawPoleKolor(wiersz, "tel_aktywny", "");

    $(wiersz).data("newRow", false);
}
