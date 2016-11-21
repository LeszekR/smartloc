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

var domylsnaSzerokoscZnacznika = 20;
var domylsnaWysokoscZnacznika = 34;

function znacznik(kolor, oznaczenie = "", gwiazdka = null){
	return {
		kolor: kolor, 
		oznaczenie: oznaczenie,
		gwiazdka: gwiazdka
	};
}

function znacznikGwiazdka(kolor, gwiazdka = null){
	return {
		kolor: kolor, 
		oznaczenie: "",
		gwiazdka: gwiazdka
	};
}

// Zamiast danych znacznika (znacznik(...)) może być ścieżka do obrazka, np {domyslny: "../graphics/samochody/samochod.png", zaznaczony: "../graphics/samochody/samochod_zaznaczony.png"}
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
	},trasa: {
		wiadomosc: {
			kierowca: {
				nadana: {
					domyslny: znacznik("#0000FF"),
					zaznaczony: znacznik("#FF00FF"),
				},
				odebrana: {
					domyslny: znacznik("#0000FF"),
					zaznaczony: znacznik("#FF00FF"),
				},
				przeczytana: {
					domyslny: znacznik("#0000FF"),
					zaznaczony: znacznik("#FF00FF"),
				}
			},
			spedytor: {
				nadana: {
					domyslny: znacznik("#00AAFF", "N"),
					zaznaczony: znacznik("#FFAAFF", "N"),
				},
				odebrana: {
					domyslny: znacznik("#00AAFF", "O"),
					zaznaczony: znacznik("#FFAAFF", "O"),
				},
				przeczytana: {
					domyslny: znacznik("#00AAFF"),
					zaznaczony: znacznik("#FFAAFF"),
				}
			}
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