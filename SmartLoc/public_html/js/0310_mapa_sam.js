
var mapaSamochodow;
var menedzerZnacznikowAut;

var oknoDaneSamochodu;

function pokazMapeSamochodow() {	
	if (mapaSamochodow == undefined){
		mapaSamochodow = utworzMape($("#samoch_mapa"));
		menedzerZnacznikowAut = new MenedzerZnacznikow(mapaSamochodow);
		
		menedzerZnacznikowAut.naZaznaczenie(ustawZaznaczenieSamochod);
		menedzerZnacznikowAut.naOdznaczenie(usunZaznaczenieSamochod);
		
		menedzerZnacznikowAut.sluchajZdarzenia("rightclick", akcjeSamochodu, "marker");
		menedzerZnacznikowAut.sluchajZdarzenia("mouseover", pokazDymekSamochodu, "marker");
		menedzerZnacznikowAut.sluchajZdarzenia("mouseout", ukryjDymekSamochodu, "marker");
		
		//menedzerZnacznikowAut.sluchajZdarzeniaGrup("mouseover", pokazDymekGrupySamochodow);
		//menedzerZnacznikowAut.sluchajZdarzeniaGrup("mouseout", ukryjDymekGrupySamochodow);
		
		
		menedzerZnacznikowAut.utworzGrupe("samochody", "../graphics/samochody/grupy/grupa_");
		
		for (var i in dane_sam){
			var samochod = dane_sam[i];
			
			var pozycja = samochodLatLng(samochod);
			if (pozycja == null){
				continue;
			}
			
			var id = samochod.nr_zlec_naszego;
			
			var opcjeZnacznika = opcjeZnacznikow.samochody.samochod;
			
			if (samochod.nowa_wiadom == "1"){
				opcjeZnacznika = opcjeZnacznika.nowaWiadomosc;
			}
			else {
				opcjeZnacznika = opcjeZnacznika.domyslny;
			}
			
			var ikonaGlowna = opcjeZnacznika.domyslny;
			var ikonaZaznaczenie = opcjeZnacznika.zaznaczony;
			
			var znacznik = new Znacznik(id, pozycja, mapaSamochodow, ikonaGlowna, ikonaZaznaczenie, dane_sam[i].wiersz);
			
			dane_sam[i].wiersz.znacznik = znacznik;
			
			znacznik.ustawDane({
				samochod: samochod,
			});
			
			menedzerZnacznikowAut.dodaj(znacznik);
			menedzerZnacznikowAut.dodajDoGrupy(znacznik, "samochody", "samochod");
		}
		
		menedzerZnacznikowAut.wycentrujWszystko();
	}
        
	pokazElement("samoch_mapa");
	ukryjElement("trasa_mapa");
}

//------------------------------------------------------------------------------
function zmienWidocznoscZnacznikaSamochodu(znacznik, widoczny){
	if (znacznik.czyWidoczny() != widoczny){
		znacznik.ustawWidocznosc(widoczny);
		if (widoczny){
			// menedzerZnacznikowAut.dodajDoGrupy(znacznik, "samochody", "samochod"); // !!!
		}
		else {
			//menedzerZnacznikowAut.usunZGrupy(znacznik); // !!!
		}
	}
}

//------------------------------------------------------------------------------
function odswiezMapeSamPoFiltrowaniu(){
	menedzerZnacznikowAut.odznaczWszystko();
	menedzerZnacznikowAut.wycentrujWszystko(true);
}

//------------------------------------------------------------------------------
function ustawZaznaczenieSamochod(znacznik){
	$(znacznik.pobierzElement()).addClass("wybrany");
	przewinDoElementu(znacznik.pobierzElement(), $("#lista"));
	menedzerZnacznikowAut.wycentrujJeden(znacznik);
	
	//menedzerZnacznikowAut.usunZGrupy(znacznik); // !!!
}

//------------------------------------------------------------------------------
function usunZaznaczenieSamochod(znacznik){
	$(znacznik.pobierzElement()).removeClass("wybrany");
	
	//menedzerZnacznikowAut.dodajDoGrupy(znacznik, "samochody", "samochod");  // !!!
}

//------------------------------------------------------------------------------
function akcjeSamochodu(znacznik){
	tworzAkcjeSamochodu($(znacznik.pobierzElement()).get(0));
    pokazElement("szyba_akcje_samochodu");
}

//------------------------------------------------------------------------------
function pokazDymekSamochodu(znacznik){
	pokazDymekGrupySamochodow([znacznik]);
}

//------------------------------------------------------------------------------
function ukryjDymekSamochodu(znacznik){
	ukryjDymekGrupySamochodow();
}

//------------------------------------------------------------------------------
function pokazDymekGrupySamochodow(znaczniki){
	var dane = [];
	
	for(i in znaczniki){
		dane[i] = znaczniki[i].pobierzDane().samochod;
	}
	
	var okno = tworzOknoDaneSamochodow(dane);

	oknoDaneSamochodu = new google.maps.InfoWindow({
		content: okno,
	});

	pokazDaneZOpoznieniem(mapaSamochodow, znaczniki[0].pobierzZnacznik(), oknoDaneSamochodu, czas_opozn_dymkow_mapy_sam);
}

//------------------------------------------------------------------------------
function ukryjDymekGrupySamochodow(znaczniki){
	anulujPokazanieDanych();
	
	if (oknoDaneSamochodu != null){
		oknoDaneSamochodu.close();
		oknoDaneSamochodu = null;
	}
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
