
var mapaSamochodow;
var menedzerZnacznikowAut;

function pokazMapeSamochodow() {	
	if (mapaSamochodow == undefined){
		mapaSamochodow = utworzMape($("#samoch_mapa"));
		menedzerZnacznikowAut = new MenedzerZnacznikow(mapaSamochodow);
		
		menedzerZnacznikowAut.utworzGrupe(1, "../graphics/samochody/grupy/grupa_");
		
		menedzerZnacznikowAut.naZaznaczenie(ustawZaznaczenieSamochod);
		menedzerZnacznikowAut.naOdznaczenie(usunZaznaczenieSamochod);
		
		for (i in dane_sam){
			var samochod = dane_sam[i];
			
			var pozycja = samochodLatLng(samochod);
			if (pozycja == null){
				continue;
			}
			
			var id = samochod.nr_zlec_naszego;
			var ikonaGlowna = "../graphics/samochody/samochod.png";
			var ikonaZaznaczenie = "../graphics/samochody/samochod_zaznaczony.png";
			var znacznik = new Znacznik(id, pozycja, mapaSamochodow, ikonaGlowna, ikonaZaznaczenie, $($("#samoch_lista_body tr")[i]));
			
			znacznik.ustawDane({
				samochod: samochod,
			});
			
			menedzerZnacznikowAut.dodaj(znacznik);
			menedzerZnacznikowAut.dodajDoGrupy(znacznik, 1);
		}
		
		pokazSamochodyNaMapie();
	}
	
	for (i in dane_sam){
		var samochod = dane_sam[i];
		var znacznik = menedzerZnacznikowAut.pobierzZnacznik(samochod.nr_zlec_naszego);
		znacznik.ustawElement($($("#samoch_lista_body tr")[i]));
	}
	
	$("#samoch_mapa").css('display', 'block');
	$("#trasa_mapa").css('display', 'none');
}

//------------------------------------------------------------------------------
function pokazSamochodyNaMapie(wysrodkuj = true, wysrodkujZaznaczony = false){
	if (wysrodkuj){
		menedzerZnacznikowAut.wycentrujWszystko();
	}
	else {
		var zaznaczone = menedzerZnacznikowAut.pobierzZaznaczone();
		if (wysrodkujZaznaczony && zaznaczone[0] !== undefined){
			menedzerZnacznikowAut.wycentrujJeden(zaznaczone[0]);
		}
	}
}

//------------------------------------------------------------------------------
function ustawZaznaczenieSamochod(znacznik){
	$(znacznik.pobierzElement()).addClass("wybrany");
	$(znacznik.pobierzElement()).get(0).scrollIntoView();
	
	menedzerZnacznikowAut.usunZGrupy(znacznik);
}

//------------------------------------------------------------------------------
function usunZaznaczenieSamochod(znacznik){
	$(znacznik.pobierzElement()).removeClass("wybrany");
	
	menedzerZnacznikowAut.dodajDoGrupy(znacznik, 1);
}

//------------------------------------------------------------------------------
function samochodLatLng(samochod){
	var lat = samochod.ost_poz_y;
	var lng = samochod.ost_poz_x;
	
	if (lat === undefined || lng === undefined){
		return null;
	}
	
	lat = parseFloat(lat.replace(",", "."));
	lng = parseFloat(lng.replace(",", "."));
	
	return {"lat": lat, "lng": lng};
}