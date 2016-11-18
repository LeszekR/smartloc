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

var opcjeZnacznikow = {
	samochody: {
		samochod: {
			domyslny: "#FF0000", // "../graphics/samochody/samochod.png"
			zaznaczony: "#FFFF00", // "../graphics/samochody/samochod_zaznaczony.png"
		},
	},
	trasa: {
		wiadomosc: {
			kierowca: {
				domyslny: "#0000FF", // "../graphics/trasa/wiad_kier.png"
				zaznaczony: "#FFFFFF", // "../graphics/trasa/wiad_kier_zazn.png"
			},
			spedytor: {
				domyslny: "#00AAFF", // "../graphics/trasa/wiad_sped.png"
				zaznaczony: "#FFFFFF", // "../graphics/trasa/wiad_sped_zazn.png"
			},
		},
		zaladunek: {
			domyslny: "#FF0000", // "../graphics/trasa/zaladunek.png"
			zaznaczony: "#FFFF00", // "../graphics/trasa/zaladunek.png"
		},
		rozladunek: { 
			domyslny: "#00FF00", // "../graphics/trasa/rozladunek.png"
			zaznaczony: "#00FFFF", // "../graphics/trasa/rozladunek.png"
		},
	}
}