// zdjęcia
var zdjecieDuze;
var margines = 0;
var zoomZdjecia = 1;
var krokZoomZdjecia = 0.05;
var xZdjeciePrzesun = 0;
var yZdjeciePrzesun = 0;


// dane
//var dane_sam = JSON.parse(dane_sam_JSON).samochody_z_bazy;
var dane_sam = [];
var dane_wiad = [];
var dane_poz = [];
var dane_adr = [];
var dane_adr_pelne = [];

// słownik
var slownik;

// elementy do ukrycia lub odkrycia przy przełączaniu ekranu na różne tryby
var samoch_html = ["samochody", "samoch_mapa",
                    "prz_sam_pozycja", 
                    "prz_sam_wiadomosc", 
                    "prz_sam_przydz_zlec", 
                    "prz_sam_odswiez",
                    "samoch_mapa"];

var wiad_html = ["wiadom_naglowki", "wiadom_lista", "trasa_mapa", 
                    "prz_wiad_akcje", 
                    "prz_wiad_mapa", 
                    "prz_wiad_samochody",
                    "trasa_mapa"];

var zdjecie_html = ["zdjecie_tekst",
                    "prz_poprzednie",
                    "prz_powieksz", 
                    "prz_zmniejsz", 
                    "prz_nastepne"];

var okno_wiad_html = ["okno_wiadomosc",
                    "prz_przeslij_dalej",
                    "prz_wiad_ok", 
                    "prz_wiad_anuluj"];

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

