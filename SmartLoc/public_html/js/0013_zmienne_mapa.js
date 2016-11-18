// rysowanie mapy
var trasaPrzejKolor = "#00FF00";
var trasaPrzejGrubosc = 5;
var trasaPrzejPrzezrocz = 1.0;

var trasaNiePrzejKolor = "#FF0000";
var trasaNiePrzejGrubosc = 5;
var trasaNiePrzejPrzezrocz = 1.0;


var klikSamTmpPodswietlKolor = "rgba(255, 0, 0, 0.5)";
var klikSamAnimacjaCzas = 750;

var mark_ik_szer = 20;
var mark_ik_wys = 34;


function daneZnacznika(oznaczenie, kolor){
	return {oznaczenie: oznaczenie, kolor: kolor};
}

function zncz(domyslnyKlr, zaznKlr){
	return {
		domyslny: daneZnacznika("", domyslnyKlr),
		zaznaczony: daneZnacznika("", zaznKlr),
	};
}

function zncz2(domyslneOzn, domyslnyKlr, zaznOzn, zaznKlr){
	return {
		domyslny: daneZnacznika(domyslneOzn, domyslnyKlr),
		zaznaczony: daneZnacznika(zaznOzn, zaznKlr),
	};
}

// Zamiast danych znacznika (zncz(...)) może być ścieżka do obrazka, np {domyslny: "../graphics/samochody/samochod.png", zaznaczony: "../graphics/samochody/samochod_zaznaczony.png"}
var opcjeZnacznikow = {
	samochody: {
		samochod: zncz("#FF0000", "#FFFF00"),
	},
	trasa: {
		wiadomosc: {
			kierowca: {
				nadana: zncz("#0000FF", "#FF00FF"),
				odebrana: zncz("#0000FF", "#FF00FF"),
				przeczytana: zncz("#0000FF", "#FF00FF"),
			},
			spedytor: {
				nadana: zncz2("N", "#00AAFF", "N", "#FFAAFF"),
				odebrana: zncz2("O", "#00AAFF", "O", "#FFAAFF"),
				przeczytana: zncz("#00AAFF", "#FFAAFF"),
			},
		},
		zaladunek: {
			domyslny: zncz2("!", "#FF0000", "!", "#FFFF00"),
			odwiedzony: zncz("#FF0000", "#FFFF00"),
		},
		rozladunek: {
			domyslny: zncz2("!", "#00FF00", "!", "#00FFFF"),
			odwiedzony: zncz("#00FF00", "#00FFFF"),
		},
	}
}