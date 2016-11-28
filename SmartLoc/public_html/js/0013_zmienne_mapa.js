// rysowanie mapy
var trasaPrzejKolor = "#00FF00";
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

function znacznik(kolor, oznaczenie = "", gwiazdka = null, szerokosc = domyslnaSzerokoscZnacznika, wysokosc = domyslnaWysokoscZnacznika){
	return {
		kolor: kolor, 
		oznaczenie: oznaczenie,
		gwiazdka: gwiazdka,
		szerokosc: szerokosc,
		wysokosc: wysokosc,
	};
}

function znacznikGwiazdka(kolor, gwiazdka = null, szerokosc = domyslnaSzerokoscZnacznika, wysokosc = domyslnaWysokoscZnacznika){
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
				domyslny: znacznik("#FF0000"),
				zaznaczony: znacznik("#FFFF00"),
			},
			nowaWiadomosc: {
				domyslny: znacznikGwiazdka("#FF0000", "#FF0000"),
				zaznaczony: znacznikGwiazdka("#FFFF00", "#FF0000"),
			}
		}
	},
	trasa: {
		wiadomosc: {
			domyslny: znacznik("#0000FF"),
			zaznaczony: znacznik("#FF00FF"),
		},
		zaladunek: {
			domyslny: {
				domyslny: znacznik("#FF0000", "!"),
				zaznaczony: znacznik("#FFFF00", "!"),
			},
			odwiedzony: {
				domyslny: znacznik("#FF0000"),
				zaznaczony: znacznik("#FFFF00"),
			}
		},
		rozladunek: {
			domyslny: {
				domyslny: znacznik("#00FF00", "!"),
				zaznaczony: znacznik("#00FFFF", "!"),
			},
			odwiedzony: {
				domyslny: znacznik("#00FF00"),
				zaznaczony: znacznik("#00FFFF"),
			}
		}
	}
}

var domyslnaSzerokoscZnacznikaGrupy = 1.2 * domyslnaSzerokoscZnacznika;
var domyslnaWysokoscZnacznikaGrupy = 1.2 * domyslnaWysokoscZnacznika;
var promienGrupowaniaPx = 20;

// Sprawdzane od góry do dołu - jeśli grupa zawiera znaczniki wszystkich podgrup, to wybierany jest odpowiedni rodzaj znacznika
// Struktura danych znacznika taka jak powyżej - dane są osobne dla typu "domyslny" i "zaznaczony". Ustawienia ikony też takie jak powyżej
var znacznikiGrup = {
	samochody: [
		{
			podgrupy: [], // default
			znacznik: {
				//domyslny: powiekszZnacznik(domyslnaSzerokoscZnacznikaGrupy, domyslnaWysokoscZnacznikaGrupy, opcjeZnacznikow.samochody.samochod.domyslny.domyslny),
				domyslny: rozszerzZnacznik("#00ff00", null, null, domyslnaSzerokoscZnacznikaGrupy, domyslnaWysokoscZnacznikaGrupy, opcjeZnacznikow.samochody.samochod.domyslny.domyslny),
				zaznaczony: powiekszZnacznik(domyslnaSzerokoscZnacznikaGrupy, domyslnaWysokoscZnacznikaGrupy, opcjeZnacznikow.samochody.samochod.domyslny.zaznaczony),
			}
		},
	],	
	trasa: [
		{
			podgrupy: ["wiadomosc", "zaladunek", "rozladunek"],
			znacznik: opcjeZnacznikow.trasa.zaladunek.domyslny
		},
		{
			podgrupy: ["wiadomosc", "zaladunek"],
			znacznik: opcjeZnacznikow.trasa.zaladunek.domyslny
		},
		{
			podgrupy: ["wiadomosc", "rozladunek"],
			znacznik: opcjeZnacznikow.trasa.rozladunek.domyslny
		},
		{
			podgrupy: ["wiadomosc"],
			znacznik: opcjeZnacznikow.trasa.wiadomosc
		},
		{
			podgrupy: ["zaladunek"],
			znacznik: opcjeZnacznikow.trasa.zaladunek.domyslny
		},
		{
			podgrupy: ["rozladunek"],
			znacznik: opcjeZnacznikow.trasa.rozladunek.domyslny
		},
	],
};



