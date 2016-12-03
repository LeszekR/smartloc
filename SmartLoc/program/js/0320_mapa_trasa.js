var mapaTrasy;
var menedzerZnacznikowTrasy;

var directionsService;
var widokTrasy = null;
var widokPozostalejTrasy = null;

var oknoDanePunktuTrasy;

function pokazMapeTrasy(zlecenie) {
	ukryjElement("samoch_mapa");
	pokazElement("trasa_mapa");

	if (mapaTrasy == undefined){
		mapaTrasy = utworzMape($("#trasa_mapa"));
		menedzerZnacznikowTrasy = new MenedzerZnacznikow(mapaTrasy);
		
		menedzerZnacznikowTrasy.sluchajZdarzenia("selected", ustawZaznaczenieTrasa);
		menedzerZnacznikowTrasy.sluchajZdarzenia("deselected", usunZaznaczenieTrasa);
		
		menedzerZnacznikowTrasy.sluchajZdarzenia("mouseenter", pokazDymekPunktuTrasy, "marker");
		menedzerZnacznikowTrasy.sluchajZdarzenia("mouseout", ukryjDymekTrasy, "marker");
		
		menedzerZnacznikowTrasy.sluchajZdarzeniaGrup("mouseenter", pokazDymekGrupyPunktowTrasy);
		menedzerZnacznikowTrasy.sluchajZdarzeniaGrup("mouseout", ukryjDymekTrasy);
		
		menedzerZnacznikowTrasy.utworzGrupe("wiadomosci", "../graphics/trasa/grupy/wiadomosci/grupa_");
		menedzerZnacznikowTrasy.utworzGrupe("zaladunki", "../graphics/trasa/grupy/zaladunki/grupa_");
		menedzerZnacznikowTrasy.utworzGrupe("rozladunki", "../graphics/trasa/grupy/rozladunki/grupa_");
		
		directionsService = new google.maps.DirectionsService();
	}
	
	narysujTrase(zlecenie);
	
	$("#wiadom_lista").click(wylaczZaznaczenie);
}

//------------------------------------------------------------------------------
function zresetujMapeTrasy(){
	if (widokTrasy != null){
		widokTrasy.setMap(null);
		if (widokPozostalejTrasy != null){
			widokPozostalejTrasy.setMap(null);
		}
		
		menedzerZnacznikowTrasy.usunWszystkie();
	}
}

//------------------------------------------------------------------------------
function narysujTrase(zlecenie){
	var pozycje = dajHistoriePozycji(zlecenie);

	var adresy = dajAdresyZlecenia(zlecenie);
	adresy.sort(sortujDataId);
	
	zresetujMapeTrasy();
	
	narysujPrzebiegTrasy(pozycje, adresy, zlecenie);
	narysujPunktyTrasy(pozycje, adresy, zlecenie);
	
	menedzerZnacznikowTrasy.wycentrujWszystko();
}

//------------------------------------------------------------------------------
function narysujPunktyTrasy(pozycje, adresy, zlecenie){
	wiadomosci = dajWiadomosci(zlecenie);
	for(w in wiadomosci){
		var wiadomosc = wiadomosci[w];
		
		var idPozycji = idOstatniejPozycjiWiad(wiadomosc);
		if (idPozycji == null){
			continue;
		}
		
		var pozycja = obiektPozycji(idPozycji);
		
		if (pozycja == null){
			continue;
		}
			
		var id = "W" + w;
		
		var opcjeZnacznika = opcjeZnacznikow.trasa.wiadomosc;
		
		var ikonaGlowna = opcjeZnacznika.domyslny;
		var ikonaZaznaczenie = opcjeZnacznika.zaznaczony;
			
		var znacznik = new Znacznik(id, pozycja, mapaTrasy, ikonaGlowna, ikonaZaznaczenie, $($(".wiadomosc")[w]));
		
		znacznik.ustawDane({
			typ: "wiadomosc",
			wiadomosc: wiadomosc,
		});
			
		menedzerZnacznikowTrasy.dodaj(znacznik);
		menedzerZnacznikowTrasy.dodajDoGrupy(znacznik, "wiadomosci");
	}
	
	for(a in adresy){
		var adres = adresy[a];
				
		var pozycja = obiektLatLng(adres);
		if (pozycja == null){			
			continue;
		}
		
		var typ = (adres.zal_rozl == "zal" ? "zaladunek" : "rozladunek");
			
		var id = "A" + a;
		
		var opcjeZnacznika = opcjeZnacznikow.trasa[typAdresu(adres)][statusAdresu(adres)];
		
		var ikonaGlowna = opcjeZnacznika.domyslny;
		var ikonaZaznaczenie = opcjeZnacznika.zaznaczony;
		
		var znacznik = new Znacznik(id, pozycja, mapaTrasy, ikonaGlowna, ikonaZaznaczenie, null);
		
		znacznik.ustawDane({
			typ: typ,
			adres: adres,
		});
			
		menedzerZnacznikowTrasy.dodaj(znacznik);
		
		if (adres.zal_rozl == "zal"){
			menedzerZnacznikowTrasy.dodajDoGrupy(znacznik, "zaladunki");
		}
		else {
			menedzerZnacznikowTrasy.dodajDoGrupy(znacznik, "rozladunki");
		}
	}
	
	menedzerZnacznikowTrasy.wycentrujWszystko();
}

//------------------------------------------------------------------------------
function nadawcaWiadomosci(wiadomosc){
	return (wiadomosc.do_kier == "1" ? "spedytor" : "kierowca");
}

//------------------------------------------------------------------------------
function statusWiadomosci(wiadomosc){
	if (wiadomosc.c_poz != ""){
		return "przeczytana";
	}
	if (wiadomosc.o_poz != ""){
		return "odebrana";
	}
	return "nadana";
}

//------------------------------------------------------------------------------
function typAdresu(adres){
	return (adres.zal_rozl == "zal" ? "zaladunek" : "rozladunek");
}

//------------------------------------------------------------------------------
function statusAdresu(adres){
	return (adres.t == "" ? "domyslny" : "odwiedzony");
}

//------------------------------------------------------------------------------
function narysujPrzebiegTrasy(pozycje, adresy, zlecenie){
	var prawidlowePozycje = [];
	for(i in pozycje){
		if (obiektLatLng(pozycje[i]) != null){
			prawidlowePozycje[prawidlowePozycje.length] = pozycje[i];
		}
	}
	  
	var trasa = [];
	
	for(i in prawidlowePozycje){
		var pozycja = prawidlowePozycje[i];
		trasa[trasa.length] = obiektLatLng(pozycja);
	}
	
	widokTrasy = new google.maps.Polyline({
		path: trasa,
		geodesic: true,
		strokeColor: trasaPrzejKolor,
		strokeOpacity: trasaPrzejPrzezrocz,
		strokeWeight: trasaPrzejGrubosc
	});

	widokTrasy.setMap(mapaTrasy);	
	
	var pozostaleAdresy = [];
	for(i in adresy){
		if (adresy[i].t == ""){
			pozostaleAdresy[pozostaleAdresy.length] = adresy[i];
		}
	}
	pozostaleAdresy.sort(sortujAdresy);
	
	var ostatniaZnanaPozycja = obiektLatLng(prawidlowePozycje[prawidlowePozycje.length - 1]);
	
	var punktyPosrednie = pozostaleAdresy.slice(0, pozostaleAdresy.length - 1)
	for(i in punktyPosrednie){
		punktyPosrednie[i] = {
			location: obiektLatLng(punktyPosrednie[i]),
			stopover: true,
		};
	}
	
	var dane = {
		origin: ostatniaZnanaPozycja,
		waypoints: punktyPosrednie,
		destination: obiektLatLng(pozostaleAdresy[pozostaleAdresy.length - 1]),
		travelMode: 'DRIVING'
	};
	
	directionsService.route(dane, function(result, status) {
		if (result.routes[0] !== undefined){
			widokPozostalejTrasy = new google.maps.Polyline({
				path: result.routes[0].overview_path,
				geodesic: true,
				strokeColor: trasaNiePrzejKolor,
				strokeOpacity: trasaNiePrzejPrzezrocz,
				strokeWeight: trasaNiePrzejGrubosc
			});

			widokPozostalejTrasy.setMap(mapaTrasy);	
		}
		else {
			widokPozostalejTrasy = null;
		}
	});
}


//------------------------------------------------------------------------------
function idOstatniejPozycjiWiad(wiadomosc){
	if (wiadomosc.c_poz != ""){
		return wiadomosc.c_poz;
	}
	if (wiadomosc.o_poz != ""){
		return wiadomosc.o_poz;
	}
	if (wiadomosc.n_poz != ""){
		return wiadomosc.n_poz;
	}
	return null;
}

//------------------------------------------------------------------------------
function ustawZaznaczenieTrasa(znacznik){
	if (znacznik.pobierzDane().typ != "wiadomosc"){
		return;
	}
	znacznik.pobierzElement().addClass("wybrany");
	przewinDoElementu(znacznik.pobierzElement(), $("#wiadom_lista"));
	menedzerZnacznikowTrasy.wycentrujJeden(znacznik);
	
	menedzerZnacznikowTrasy.usunZGrupy(znacznik);
}

//------------------------------------------------------------------------------
function usunZaznaczenieTrasa(znacznik){	
	if (znacznik.pobierzDane().typ != "wiadomosc"){
		return;
	}
	znacznik.pobierzElement().removeClass("wybrany");
	
	menedzerZnacznikowTrasy.dodajDoGrupy(znacznik, "wiadomosci");
}

//------------------------------------------------------------------------------
function wylaczZaznaczenie(e){
	if ($(e.target).is("#wiadom_lista")){
		menedzerZnacznikowTrasy.odznaczWszystko();
	}
}

//------------------------------------------------------------------------------
function pokazDymekPunktuTrasy(znacznik){
	var dane = przygotujDaneTrasy([znacznik]);
	var opoznienie;
	
	if (znacznik.pobierzDane().typ == "wiadomosc"){
		opoznienie = czas_opozn_dymkow_mapy_wiad;
	}
	else {
		opoznienie = czas_opozn_dymkow_mapy_adres;
	}

	menedzerZnacznikowTrasy.pokazInformacje(znacznik, dane, opoznienie);
}

//------------------------------------------------------------------------------
function pokazDymekGrupyPunktowTrasy(grupa){
	var dane = przygotujDaneTrasy(grupa.wszystkieZnaczniki());
	
	menedzerZnacznikowTrasy.pokazInformacje(grupa, dane, czas_opozn_dymkow_mapy_wiad);
}

//------------------------------------------------------------------------------
function ukryjDymekTrasy(){
	menedzerZnacznikowTrasy.ukryjInformacje();
}

//------------------------------------------------------------------------------
function przygotujDaneTrasy(znaczniki){
	var dane = [];
	
	for(i in znaczniki){
		var znacznik = znaczniki[i];
		
		if (znacznik.pobierzDane().typ == "wiadomosc"){
			dane[i] = znacznik.pobierzDane().wiadomosc;
		}
		else {
			dane[i] = znacznik.pobierzDane().adres;
		}
		dane[i].typ = znacznik.pobierzDane().typ;
	}
	
	return tworzOknoDaneTrasy(dane);
}

//------------------------------------------------------------------------------
function sortujDataId(a, b){
	if (a.t != b.t){
		return parseInt(a.t) - parseInt(b.t);
	}
	return parseInt(a.id) - parseInt(b.id);
}

//------------------------------------------------------------------------------
function sortujAdresy(a, b){
	return parseInt(a.kolejn) - parseInt(b.kolejn);
}