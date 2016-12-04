

function tworzOknoDaneSamochodow(samochody){
	var wynik = "<div>";
	
	for(i in samochody){
		var samochod = samochody[i];
		
		if ($(samochod.wiersz).hasClass("wybrany")){
			wynik += "<div><b>" + samochod.nr_zlec_naszego + "</b></div>";
		}
		else {
			wynik += "<div>" + samochod.nr_zlec_naszego + "</div>";
		}
	}
	
	wynik += "</div>";
	return wynik;
}