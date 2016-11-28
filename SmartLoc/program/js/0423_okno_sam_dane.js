

function tworzOknoDaneSamochodow(samochody){
	var wynik = "<div>";
	
	for(i in samochody){
		var samochod = samochody[i];
		wynik += "<div>" + samochod.nr_zlec_naszego + "</div>";
	}
	
	wynik += "</div>";
	return wynik;
}