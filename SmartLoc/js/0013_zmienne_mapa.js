// rysowanie mapy
//var trasaPrzejKolor = "#00FF00";
var trasaPrzejKolor = "rgb(0,128,0)";
var trasaPrzejGrubosc = 5;
var trasaPrzejPrzezrocz = 1.0;

var trasaNiePrzejKolor = "#FF0000";
var trasaNiePrzejGrubosc = 5;
var trasaNiePrzejPrzezrocz = 1.0;


var klikSamTmpPodswietlKolor = "rgba(255, 0, 0, 0.5)";
var klikSamAnimacjaCzas = 750;

var czas_opozn_dymkow_mapy_sam = 300;
var czas_opozn_dymkow_mapy_wiad = 500;
var czas_opozn_dymkow_mapy_adres = 500;

var domyslnaSzerokoscZnacznika = 20;
var domyslnaWysokoscZnacznika = 34;

var dolnyMarginesDymkow = 5;

function zncz(kolor, oznaczenie, gwiazdka, szerokosc, wysokosc){
	if (oznaczenie === undefined){
		oznaczenie = "";
	}
	if (szerokosc === undefined){
		szerokosc = domyslnaSzerokoscZnacznika;
	}
	if (wysokosc === undefined){
		wysokosc = domyslnaWysokoscZnacznika;
	}

	return {
		kolor: kolor, 
		oznaczenie: oznaczenie,
		gwiazdka: gwiazdka,
		szerokosc: szerokosc,
		wysokosc: wysokosc,
	};
}

function znacznikGwiazdka(kolor, gwiazdka, szerokosc, wysokosc){
	if (szerokosc === undefined){
		szerokosc = domyslnaSzerokoscZnacznika;
	}
	if (wysokosc === undefined){
		wysokosc = domyslnaWysokoscZnacznika;
	}

	return {
		kolor: kolor, 
		oznaczenie: "",
		gwiazdka: gwiazdka,
		szerokosc: szerokosc,
		wysokosc: wysokosc,
	};
}

function rozszerzZnacznik(kolor, oznaczenie, gwiazdka, szerokosc, wysokosc, znacznik){
	var dane = {
		kolor: kolor, 
		oznaczenie: oznaczenie,
		gwiazdka: gwiazdka,
		szerokosc: szerokosc,
		wysokosc: wysokosc,
	};
	
	// Przepisanie brakujących danych
	for (klucz in znacznik){
		if (dane[klucz] == undefined){
			dane[klucz] = znacznik[klucz];
		}
	}
	
	return dane;
}

function powiekszZnacznik(szerokosc, wysokosc, znacznik){
	return rozszerzZnacznik(null, null, null, szerokosc, wysokosc, znacznik);
}

// Zamiast danych znacznika (znacznik(...)) może być ścieżka do obrazka, np {domyslny: {link: "../graphics/samochody/samochod.png"}, zaznaczony: {link: "../graphics/samochody/samochod_zaznaczony.png"}, wysokosc: 20, szerokosc: 20}
var opcjeZnacznikow = {
	samochody: {
		samochod: {
			domyslny: {
				domyslny: zncz("#FF0000"),
				zaznaczony: zncz("#FFFF00"),
			},
			nowaWiadomosc: {
				domyslny: znacznikGwiazdka("#FF0000", "#FF0000"),
				zaznaczony: znacznikGwiazdka("#FFFF00", "#FF0000"),
			}
		},
		noweZlecenie: {
			domyslny: zncz("#0000FF"),
			zaznaczony: zncz("#0000CC"),
		}
	},
	trasa: {
		wiadomosc: {
			domyslny: zncz("#0000FF"),
			zaznaczony: zncz("#FF00FF"),
		},
		zaladunek: {
			domyslny: {
				domyslny: zncz("#FF0000", "!"),
				zaznaczony: zncz("#FFFF00", "!"),
			},
			odwiedzony: {
				domyslny: zncz("#FF0000"),
				zaznaczony: zncz("#FFFF00"),
			}
		},
		rozladunek: {
			domyslny: {
				domyslny: zncz("#00FF00", "!"),
				zaznaczony: zncz("#00FFFF", "!"),
			},
			odwiedzony: {
				domyslny: zncz("#00FF00"),
				zaznaczony: zncz("#00FFFF"),
			}
		}
	}
}

var domyslnaSzerokoscZnacznikaGrupy = 1.2 * domyslnaSzerokoscZnacznika;
var domyslnaWysokoscZnacznikaGrupy = 1.2 * domyslnaWysokoscZnacznika;
var promienGrupowaniaPx = 25;

// Sprawdzane od góry do dołu - jeśli grupa zawiera znaczniki wszystkich podgrup, to wybierany jest odpowiedni rodzaj znacznika
// Struktura danych znacznika taka jak powyżej - dane są osobne dla typu "domyslny" i "zaznaczony". Ustawienia ikony też takie jak powyżej
var znacznikiGrup = {
	samochody: [
		{
			podgrupy: [], // default
			znacznik: {
				//domyslny: powiekszZnacznik(domyslnaSzerokoscZnacznikaGrupy, domyslnaWysokoscZnacznikaGrupy, opcjeZnacznikow.samochody.samochod.domyslny.domyslny),
				domyslny: rozszerzZnacznik("#cccc00", null, null, domyslnaSzerokoscZnacznikaGrupy, domyslnaWysokoscZnacznikaGrupy, opcjeZnacznikow.samochody.samochod.domyslny.domyslny),
				zaznaczony: powiekszZnacznik(domyslnaSzerokoscZnacznikaGrupy, domyslnaWysokoscZnacznikaGrupy, opcjeZnacznikow.samochody.samochod.domyslny.zaznaczony),
			}
		},
	],	
	trasa: [
		{
			podgrupy: ["wiadomosc", "zaladunek", "rozladunek"],
			znacznik: opcjeZnacznikow.trasa.zaladunek.odwiedzony
		},
		{
			podgrupy: ["wiadomosc", "zaladunek"],
			znacznik: opcjeZnacznikow.trasa.zaladunek.odwiedzony
		},
		{
			podgrupy: ["wiadomosc", "rozladunek"],
			znacznik: opcjeZnacznikow.trasa.rozladunek.odwiedzony
		},
		{
			podgrupy: ["wiadomosc"],
			znacznik: opcjeZnacznikow.trasa.wiadomosc
		},
		{
			podgrupy: ["zaladunek"],
			znacznik: opcjeZnacznikow.trasa.zaladunek.odwiedzony
		},
		{
			podgrupy: ["rozladunek"],
			znacznik: opcjeZnacznikow.trasa.rozladunek.odwiedzony
		},
	],
};



var maksOdlegloscKm = 200; // Dalej niż na tyle kilometrów kierowca nie pojedzie do nowego zlecenia
var czasRozladunku = 120; // W minutach
var maksPredkoscSrednia = 140; // km/h - może być blizej niż maksOdlegloscKm od danego miejsca, ale ma nie jechać jak wariat
