
var mapaSamochodow;
var menedzerZnacznikowAut;

var oknoDaneSamochodu;

function pokazMapeSamochodow() {
	var pierwszePokazanie = false;
	pokazElement("samoch_mapa");
	
	if (mapaSamochodow == undefined){
		pierwszePokazanie = true;
		
		mapaSamochodow = utworzMape($("#samoch_mapa"));
		menedzerZnacznikowAut = new MenedzerZnacznikow(mapaSamochodow, {
			zaawansowaneZaznaczanie: true
		});
		
		menedzerZnacznikowAut.sluchajZdarzenia("selected", ustawZaznaczenieSamochod);
		menedzerZnacznikowAut.sluchajZdarzenia("deselected", usunZaznaczenieSamochod);
		
		menedzerZnacznikowAut.sluchajZdarzenia("rightclick", akcjeSamochodu, "marker");
		menedzerZnacznikowAut.sluchajZdarzenia("mouseenter", pokazDymekSamochodu, "marker");
		menedzerZnacznikowAut.sluchajZdarzenia("click", pokazDymekSamochodu, "marker");
		menedzerZnacznikowAut.sluchajZdarzenia("mouseout", ukryjDymekSamochodow, "marker");
		
		menedzerZnacznikowAut.sluchajZdarzeniaGrup("mouseenter", pokazDymekGrupySamochodow);
		menedzerZnacznikowAut.sluchajZdarzeniaGrup("click", pokazDymekGrupySamochodow);
		menedzerZnacznikowAut.sluchajZdarzeniaGrup("mouseout", ukryjDymekSamochodow);
		
		
		menedzerZnacznikowAut.utworzGrupe("samochody", znacznikiGrup.samochody);
		
		for (var i in dane_sam){
			var samochod = dane_sam[i];
			addCarOntoMap(samochod);
		}
	}
	
	
	if (pierwszePokazanie){
		menedzerZnacznikowAut.wycentrujWszystko();
	}
}

//------------------------------------------------------------------------------
function addCarOntoMap(samochod){
	var pozycja = samochodLatLng(samochod);
	if (pozycja == null){
		return;
	}
	
	var id = samochod.sam_nr_rej;
	
	var opcjeZnacznika = opcjeZnacznikow.samochody.samochod;
	
	if (samochod.nowa_wiadom == "1"){
		opcjeZnacznika = opcjeZnacznika.nowaWiadomosc;
	}
	else {
		opcjeZnacznika = opcjeZnacznika.domyslny;
	}
	
	var ikonaGlowna = opcjeZnacznika.domyslny;
	var ikonaZaznaczenie = opcjeZnacznika.zaznaczony;
	
	var znacznik = new Znacznik(id, pozycja, mapaSamochodow, ikonaGlowna, ikonaZaznaczenie, samochod.wiersz);
	
	samochod.znacznik = znacznik;
	
	znacznik.ustawDane({
		samochod: samochod,
	});
	
	menedzerZnacznikowAut.dodaj(znacznik);
	menedzerZnacznikowAut.dodajDoGrupy(znacznik, "samochody", "samochod");
}

//------------------------------------------------------------------------------
function refreshCarOnMap(samochod){
	deleteCarFromMap(samochod);
	addCarOntoMap(samochod);
}

//------------------------------------------------------------------------------
function deleteCarFromMap(samochod){
	menedzerZnacznikowAut.usun(samochod.sam_nr_rej);
}

//------------------------------------------------------------------------------
function zmienWidocznoscZnacznikaSamochodu(znacznik, widoczny){
	if (znacznik.czyWidoczny() != widoczny){
		znacznik.ustawWidocznosc(widoczny);
	}
}

//------------------------------------------------------------------------------
function odswiezMapeSamPoFiltrowaniu(background){
	if (background == undefined){
		background = true;
	}
		
	if (!background){
		menedzerZnacznikowAut.odznaczWszystko();
		menedzerZnacznikowAut.wycentrujWszystko();
		menedzerZnacznikowAut.odswiezGrupy();
	}
}

//------------------------------------------------------------------------------
function ustawZaznaczenieSamochod(znacznik){
	$(znacznik.pobierzElement()).addClass("wybrany");
	przewinDoElementu(znacznik.pobierzElement(), $("#samoch_lista"));
}

//------------------------------------------------------------------------------
function usunZaznaczenieSamochod(znacznik){
	$(znacznik.pobierzElement()).removeClass("wybrany");
}

//------------------------------------------------------------------------------
function akcjeSamochodu(znacznik){
	tworzAkcjeSamochodu($(znacznik.pobierzElement()).get(0));
    pokazElement("szyba_akcje_samochodu");
}

//------------------------------------------------------------------------------
function pokazDymekSamochodu(znacznik){
	var dane = przygotujDaneSamochodow([znacznik]);

	menedzerZnacznikowAut.pokazInformacje(znacznik, dane, czas_opozn_dymkow_mapy_sam);
}

//------------------------------------------------------------------------------
function pokazDymekGrupySamochodow(grupa){
	var dane = przygotujDaneSamochodow(grupa.wszystkieZnaczniki());

	menedzerZnacznikowAut.pokazInformacje(grupa, dane, czas_opozn_dymkow_mapy_sam);
}

//------------------------------------------------------------------------------
function przygotujDaneSamochodow(znaczniki){
	var dane = [];
	
	for(i in znaczniki){
		dane[i] = znaczniki[i].pobierzDane().samochod;
	}
	
	return tworzOknoDaneSamochodow(dane);
}

//------------------------------------------------------------------------------
function ukryjDymekSamochodow(){
	menedzerZnacznikowAut.ukryjInformacje();
}

//------------------------------------------------------------------------------
function samochodLatLng(samochod){	
	var lat = samochod.ost_poz_y;
	var lng = samochod.ost_poz_x;
	
	if (lat === undefined || lng === undefined){
		return obiektLatLng(samochod);
	}
	
	if (lat === "" || lng === ""){
		return obiektLatLng(samochod);
	}
	
	lat = parseFloat(lat.replace(",", "."));
	lng = parseFloat(lng.replace(",", "."));
	
	return {"lat": lat, "lng": lng};
}
