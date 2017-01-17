

function tworzOknoDaneTrasy(punkty){
	var wynik = "<div>";
	
	for(i in punkty){
		var punkt = punkty[i];
		if (punkt.typ == "wiadomosc"){ // wiadomosc/zaladunek/rozladunek
			var wiadomosc = punkt;
			wynik += "<div>" + wiadomosc.tresc + "</div>";
		}
		else {
			var adres = punkt;
			wynik += "<div>" + adres.kod + "</div>";
		}
	}
	
	wynik += "</div>";
	return wynik;
}