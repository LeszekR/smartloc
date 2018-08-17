// elementy do ukrycia lub odkrycia przy przełączaniu ekranu na różne tryby
var samoch_html = [
    "samochody",
    "prz_sam_zaznacz", 
    "prz_sam_pozycja",
    "prz_sam_wiadomosc",
    "prz_sam_zlecenia",
    "prz_sam_odswiez"];

var wiad_html = [
    "trasa_mapa",
    "wiadom_naglowki", 
    "wiadom_lista", 
    "prz_wiad_akcje",
    "prz_wiad_mapa",
    "prz_wiad_samochody"];

var zdjecie_html = [
    "zdjecie_tekst",
    "prz_poprzednie",
    "prz_powieksz",
    "prz_zmniejsz",
    "prz_nastepne"];

var wyslij_wiad = [
    "okno_wiadomosc",
    "prz_przeslij_dalej",
    "prz_wiad_ok",
    "prz_wiad_anuluj"];

var zlec_html = [
    "zlecenia", 
    "prz_zlec_szukaj",
    "prz_zlec_odswiez",
    "prz_wiad_samochody"];

//==============================================================================
function htmlWierszSamochod(dane, czasOdpyt) {
    
    var wiersz = dane["wiersz"];
    var newRow = $(wiersz).data("newRow");

    wstawChkb(wiersz, newRow, "wybierz");
    wstawPoleKolor(wiersz, newRow, "ost_odpyt", czasOdpyt);
    wstawTekst(wiersz, newRow, "nr_zlec_naszego", dane["nr_zlec_naszego"]);
    wstawTekst(wiersz, newRow, "klient", dane["klient"]);
    wstawTekst(wiersz, newRow, "nr_zlec_klienta", dane["nr_zlec_klienta"]);
    wstawTekst(wiersz, newRow, "przewoznik", dane["przewoznik"]);
    wstawTekst(wiersz, newRow, "kierowca", dane["kierowca"]);
    wstawTekst(wiersz, newRow, "sam_nr_rej", dane["sam_nr_rej"] + " " + dane["nacz_nr_rej"]);
    wstawTekst(wiersz, newRow, "status", dane["status"]);
    wstawPoleKolor(wiersz, newRow, "czas_dojazdu", dajCzasTxt(dane["czas_dojazdu"],'s'));
    wstawTekst(wiersz, newRow, "spedytorzy", dane["spedytorzy"]);
    wstawPoleKolor(wiersz, newRow, "nowa_wiadom", "");
    wstawPoleKolor(wiersz, newRow, "tel_aktywny", "");

    $(wiersz).data("newRow", false);
}
