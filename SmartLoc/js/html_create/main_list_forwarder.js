// elementy do ukrycia lub odkrycia przy przełączaniu ekranu na różne tryby
var samoch_html = [
    "samochody", 
    "samoch_mapa",
    "prz_sam_pozycja",
    "prz_sam_wiadomosc",
    "prz_zlec_przydziel",
//    "prz_sam_zlecenia",
    "prz_sam_odswiez",
    "samoch_mapa",
    "prz_sam_zaznacz"];

var zlec_html = [
    "zlecenia", 
    "samoch_mapa",
    "prz_wiad_samochody"];

var wiad_html = [
    "wiadom_naglowki", 
    "wiadom_lista", 
    "trasa_mapa",
    "prz_wiad_akcje",
    "prz_wiad_mapa",
    "prz_wiad_samochody",
    "trasa_mapa"];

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

//==============================================================================
function htmlWierszSamochod(wrsz, czasOdpyt, czasDojazdu) {

    var wr = ""
    wr = wr + wstawChkb("wybierz");
    wr = wr + wstawPoleKolor("ost_odpyt", czasOdpyt);
    wr = wr + wstawTekst("nr_zlec_naszego", wrsz["nr_zlec_naszego"]);
    wr = wr + wstawTekst("klient", wrsz["klient"]);
    wr = wr + wstawTekst("nr_zlec_klienta", wrsz["nr_zlec_klienta"]);
    wr = wr + wstawTekst("przewoznik", wrsz["przewoznik"]);
    wr = wr + wstawTekst("kierowca", wrsz["kierowca"]);
    wr = wr + wstawTekst("sam_nr_rej", wrsz["sam_nr_rej"] + " " + wrsz["nacz_nr_rej"]);
    wr = wr + wstawTekst("status", wrsz["status"]);
    wr = wr + wstawPoleKolor("czas_dojazdu", czasDojazdu);
    wr = wr + wstawTekst("spedytorzy", wrsz["spedytorzy"]);
    wr = wr + wstawPoleKolor("nowa_wiadom", "");
    wr = wr + wstawPoleKolor("tel_aktywny", "");

    return wr;
}
