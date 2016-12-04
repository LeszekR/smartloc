
// zdjęcia
//var adrZdjecMalych = "c:/Programy/004_00_SmartLoc/SmartLoc/public_html/dane/zdjecia/male/";
var zdjecieDuze;
var margines = 0;
var krokZoomZdjecia = 10;
var ustawZoomZdjecia = 1;
var adrZdjecMalych = "../dane/zdjecia/male/";
var adrZdjecDuzych = "../dane/zdjecia/duze/";


// te kolumny są różne dla różnych użytkowników - spedytor, klient, przewoźnik
var kolumnyListySamochodow = {
    czas_od_odpyt: 0,
    nr_zlec_naszego: 1,
    klient: 2,
    nr_zlec_klienta: 3,
    przewoznik: 4,
    kierowca: 5,
    samochod: 6,
    status_zalad_rozlad: 8,
    czas_dojazdu: 7,
    spedytor: 9,
    wiadom_nieodczyt: 11,
    apk_tel_aktywna: 12,
}

// dane
var dane_sam = JSON.parse(dane_samoch_JSON).samochody_z_bazy;
var dane_wiad;
var dane_poz;
var dane_adr;

// słownik
var slownik;

// elementy do ukrycia lub odkrycia przy przełączaniu ekranu na różne tryby
var samoch_html = ["samochody", 
                    "prz_sam_pozycja", 
                    "prz_sam_wiadomosc", 
                    "prz_sam_przydz_zlec", 
                    "prz_sam_odswiez"];

var wiad_html = ["wiadom_naglowki", "wiadom_lista", 
                    "prz_wiad_akcje", 
                    "prz_wiad_mapa", 
                    "prz_wiad_samochody"];

var zdjecie_html = ["wiadomosc_zdjecie_duze",
                    "prz_poprzednie",
                    "prz_powieksz", 
                    "prz_zmniejsz", 
                    "prz_nastepne"];

// wielkość liter
var wielkosc_liter_skok = 0;
var wielkosc_liter = 0;
var wielkosc_liter_max = 0;
var wielkosc_liter_min = 0;

// inne
var min_odleglosc_znacznikow = 0;
var max_dlugosc_sms = 0;
var nr_tel_kontaktowy_dla_kierowcow = 0;
var max_n_zlecen_zamknietych = 0;
var godz_kontroli_aut = 0;
var info_które_pola_wymagane = 0;

// interwały akcji powtarzanych cyklicznie
var interwal_kontroli_wlaczenia_apk = 0;

//godz wyprzedzenia spodziewanego dojazdu przed terminem
var czas_dojazdu_zolty = 3;    
var czas_dojazdu_czerwony = 1;

// progowe czasy
var czekaj_na_odbior_wiad = 0;
var prog_czasu_czytania = 0;
var min_bez_odbioru_wiad_czerwony = 0;
var godz_od_odpyt_czerwony = 6;
var min_od_odpyt_czerwony = 0;
var godz_od_odpyt_zolty = 3;
var min_od_odpyt_zolty = 0;

// przeliczenie progowych czasów na minuty
czas_dojazdu_zolty = czas_dojazdu_zolty * 60;
czas_dojazdu_czerwony = czas_dojazdu_czerwony * 60;
godz_od_odpyt_czerwony = godz_od_odpyt_czerwony * 60;
godz_od_odpyt_zolty = godz_od_odpyt_zolty * 60;

// parametry sortowania
var sortMem = {
    nag_wybierz: 1,
    nag_ost_odpyt: 1,
    nag_nr_zlec_naszego: 1,
    nag_klient: 1,
    nag_nr_zlec_klienta: 1,
    nag_przewoznik: 1,
    nag_kierowca: 1,
    nag_sam_nr_rej: 1,
    nag_status: 1,
    nag_czas_dojazdu: 1,
    nag_spedytorzy: 1,
    nag_nowa_wiadom: 0,
    nag_tel_aktywny: 1,

    kolumna: "",
    kierunek: 1,
    teraz: 0
}

