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


function daneZnacznika(domyslny, zaznaczony){
	return {domyslny: domyslny, zaznaczony: zaznaczony};
}

// Zamiast koloruy może być ścieżka, np "../graphics/samochody/samochod.png"
var opcjeZnacznikow = {
	samochody: {
		samochod: daneZnacznika("#FF0000", "#FFFF00"),
	},
	trasa: {
		wiadomosc: {
			kierowca: daneZnacznika("#0000FF", "#FF00FF"),
			spedytor: daneZnacznika("#00AAFF", "#FFAAFF"),
		},
		zaladunek: daneZnacznika("#FF0000", "#FFFF00"),
		rozladunek: daneZnacznika("#00FF00", "#00FFFF"),
	}
}