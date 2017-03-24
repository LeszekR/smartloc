//------------------------------------------------------------------------------
function tworzOknoDaneSamochodow(samochody){
	if (ostatnieDaneNowychZlecen == null || activeView != "orders"){
		return createCarDataWindow(samochody);
	}
	return createCarDataWindowForOrder(samochody);
}

//------------------------------------------------------------------------------
function createCarDataWindow(samochody){
	var wynik = "<div>";
	
	for(i in samochody){
		var samochod = samochody[i];
		
		if ($(samochod.wiersz).hasClass("wybrany")){
			wynik += "<div><b>" + samochod.sam_nr_rej + "</b></div>";
		}
		else {
			wynik += "<div>" + samochod.sam_nr_rej + "</div>";
		}
	}
	
	wynik += "</div>";
	return wynik;
}

//------------------------------------------------------------------------------
function createCarDataWindowForOrder(samochody){
	var wynik = "<div>";
	
	for(i in samochody){
		var samochod = samochody[i];
				
		if (samochod == undefined){
			continue;
		}
				
		var dane;
		for(j in ostatnieDaneNowychZlecen.samochody){
			var daneSam = ostatnieDaneNowychZlecen.samochody[j];
			if (samochod.sam_nr_rej != undefined && daneSam.dane.sam_nr_rej == samochod.sam_nr_rej){
				dane = daneSam;
				break;
			}
		}
		
		wynik += "<div>";
		wynik += "<b>";
		wynik += samochod.sam_nr_rej;
		wynik += "</b>";
		wynik += "<p>Koniec zlecenia: " + data(dane.koniecZlecenia) + "</p>";
		wynik += "<p>Czas przybycia: " + data(dane.czasPrzybycia) + "</p>";
		wynik += "<p>Czas przejazdu " + dajCzasTxt(dane.czas * 60, "s") + "</p>";
		wynik += "<p>Odległość: " + dane.odleglosc + "km</p>";
		
		wynik += "<p>Zapas czasu " + dajCzasTxt((ostatnieDaneNowychZlecen.czas - dane.czasPrzybycia) * 60, "s") + "</p>";
		
		wynik += "</div>";
	}
	
	wynik += "</div>";
	return wynik;
}

//------------------------------------------------------------------------------
function data(czas){
	date = new Date(czas*60000);
	return date.toLocaleDateString() + " " + date.toLocaleTimeString();
}
