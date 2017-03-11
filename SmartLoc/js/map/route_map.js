var routeMap;
var routeMapMarkerManager;

var directionsService;
var routeViewPolyline = null;
var remainingRouteViewPolyline = null;

var previousOrder = null;

function pokazMapeTrasy(order) {

	if (routeMap == undefined){
		routeMap = utworzMape($("#trasa_mapa"));
		routeMapMarkerManager = new MenedzerZnacznikow(routeMap);
		
		routeMapMarkerManager.sluchajZdarzenia("selected", ustawZaznaczenieTrasa);
		routeMapMarkerManager.sluchajZdarzenia("deselected", usunZaznaczenieTrasa);
		
		routeMapMarkerManager.sluchajZdarzenia("mouseenter", showRoutePointDataWindow, "marker");
		routeMapMarkerManager.sluchajZdarzenia("click", showRoutePointDataWindow, "marker");
		routeMapMarkerManager.sluchajZdarzenia("mouseout", hideRoutePointDataWindow, "marker");
		
		routeMapMarkerManager.sluchajZdarzeniaGrup("mouseenter", showRoutePointsGroupDataWindow);
		routeMapMarkerManager.sluchajZdarzeniaGrup("click", showRoutePointsGroupDataWindow);
		routeMapMarkerManager.sluchajZdarzeniaGrup("mouseout", hideRoutePointDataWindow);
		
		routeMapMarkerManager.utworzGrupe("trasa", znacznikiGrup.trasa);
		
		directionsService = new google.maps.DirectionsService();
	}
	
	narysujTrase(order);
	
	if (order != previousOrder){
		centerRouteMap();
	}
	previousOrder = order;
	
	$("#wiadom_lista").click(wylaczZaznaczenie);

	dodajAkcjeMapyTrasy();
}

//------------------------------------------------------------------------------
function centerRouteMap(){
	var bounds = new google.maps.LatLngBounds();
	
	for(w in dane_wiad){
		var message = dane_wiad[w];
		
		var locationId = idOstatniejPozycjiWiad(message);
		if (locationId == null){
			continue;
		}
		
		var location = obiektPozycji(locationId);
		
		if (location == null){
			continue;
		}
		bounds.extend(location);
	}
	
	for(a in dane_adr){
		var address = dane_adr[a];
				
		var location = obiektLatLng(address);
		if (location == null){			
			continue;
		}
		bounds.extend(location);
	}
	
	for(i in dane_poz){
		var location = obiektLatLng(dane_poz[i]);
		if (location == null){			
			continue;
		}
		bounds.extend(location);
	}
	
	routeMap.fitBounds(bounds);
}

//------------------------------------------------------------------------------
function zresetujMapeTrasy(){
	if (routeViewPolyline != null){
		routeViewPolyline.setMap(null);
		if (remainingRouteViewPolyline != null){
			remainingRouteViewPolyline.setMap(null);
		}
		
		routeMapMarkerManager.usunWszystkie();
	}
}

//------------------------------------------------------------------------------
function narysujTrase(order){
//	var adresy = dajAdresyZlecenia(order);
	var adresy = dane_adr;
	adresy.sort(addressesDateIdSortFunction);
	
	zresetujMapeTrasy();
	
	narysujPrzebiegTrasy(adresy, order);
	narysujPunktyTrasy(adresy, order);
}

//------------------------------------------------------------------------------
function narysujPunktyTrasy(adresy, order){
	for(w in dane_wiad){
		var wiadomosc = dane_wiad[w];
		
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
			
		var znacznik = new Znacznik(id, pozycja, routeMap, ikonaGlowna, ikonaZaznaczenie, $($(".wiadomosc>*")[w]));
		
		znacznik.ustawDane({
			typ: "wiadomosc",
			wiadomosc: wiadomosc,
		});
			
		routeMapMarkerManager.dodaj(znacznik);
		routeMapMarkerManager.dodajDoGrupy(znacznik, "trasa", "wiadomosc");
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
		
		var znacznik = new Znacznik(id, pozycja, routeMap, ikonaGlowna, ikonaZaznaczenie, null);
		
		znacznik.ustawDane({
			typ: typ,
			adres: adres,
		});
			
		routeMapMarkerManager.dodaj(znacznik);
		
		routeMapMarkerManager.dodajDoGrupy(znacznik, "trasa", typ);
	}
	
	routeMapMarkerManager.wycentrujWszystko();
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
	//return (adres.t == "" ? "domyslny" : "odwiedzony");
        //!!!!!!!!
        return (adres.zal_rozl == "zal" ? "domyslny" : "odwiedzony");
}

//------------------------------------------------------------------------------
function narysujPrzebiegTrasy(adresy, order){
	var correctPositions = [];
	for(i in dane_poz){
		if (obiektLatLng(dane_poz[i]) != null){
			correctPositions[correctPositions.length] = dane_poz[i];
		}
	}
	  
	var route = [];
	
	for(i in correctPositions){
		var position = correctPositions[i];
		route[route.length] = obiektLatLng(position);
	}
	
	routeViewPolyline = new google.maps.Polyline({
		path: route,
		geodesic: true,
		strokeColor: trasaPrzejKolor,
		strokeOpacity: trasaPrzejPrzezrocz,
		strokeWeight: trasaPrzejGrubosc
	});

	routeViewPolyline.setMap(routeMap);	
	
	var remainingAddresses = [];
	for(i in adresy){
		if (statusAdresu(adresy[i]) != "odwiedzony"){
			remainingAddresses[remainingAddresses.length] = adresy[i];
		}
	}
	remainingAddresses.sort(addressesSortFunction);
	
	var lastKnownPosition = obiektLatLng(correctPositions[correctPositions.length - 1]);
	
	var waypoints = remainingAddresses.slice(0, remainingAddresses.length - 1)
	for(i in waypoints){
		waypoints[i] = {
			location: obiektLatLng(waypoints[i]),
			stopover: true,
		};
	}
	
	var data = {
		origin: lastKnownPosition,
		waypoints: waypoints,
		destination: obiektLatLng(remainingAddresses[remainingAddresses.length - 1]),
		travelMode: 'DRIVING'
	};
	
	directionsService.route(data, function(result, status) {
		if (result.routes[0] !== undefined){
			remainingRouteViewPolyline = new google.maps.Polyline({
				path: result.routes[0].overview_path,
				geodesic: true,
				strokeColor: trasaNiePrzejKolor,
				strokeOpacity: trasaNiePrzejPrzezrocz,
				strokeWeight: trasaNiePrzejGrubosc
			});

			remainingRouteViewPolyline.setMap(routeMap);	
		}
		else {
			remainingRouteViewPolyline = null;
		}
	});
}


//------------------------------------------------------------------------------
function idOstatniejPozycjiWiad(message){
	if (message.c_poz != ""){
		return message.c_poz;
	}
	if (message.o_poz != ""){
		return message.o_poz;
	}
	if (message.n_poz != ""){
		return message.n_poz;
	}
	return null;
}

//------------------------------------------------------------------------------
function ustawZaznaczenieTrasa(marker){
	if (marker.pobierzDane().typ != "wiadomosc"){
		return;
	}
	marker.pobierzElement().addClass("wybrany");
	przewinDoElementu(marker.pobierzElement(), $("#wiadom_lista"));
	routeMapMarkerManager.wycentrujJeden(marker);
}

//------------------------------------------------------------------------------
function usunZaznaczenieTrasa(marker){	
	if (marker.pobierzDane().typ != "wiadomosc"){
		return;
	}
	marker.pobierzElement().removeClass("wybrany");
}

//------------------------------------------------------------------------------
function wylaczZaznaczenie(e){
	if ($(e.target).is("#wiadom_lista")){
		routeMapMarkerManager.odznaczWszystko();
	}
}

//------------------------------------------------------------------------------
function showRoutePointDataWindow(marker){
	var data = prepareRouteData([marker]);
	var delay;
	
	if (marker.pobierzDane().typ == "wiadomosc"){
		delay = czas_opozn_dymkow_mapy_wiad;
	}
	else {
		delay = czas_opozn_dymkow_mapy_adres;
	}

	routeMapMarkerManager.pokazInformacje(marker, data, delay);
}

//------------------------------------------------------------------------------
function showRoutePointsGroupDataWindow(grupa){
	var data = prepareRouteData(grupa.wszystkieZnaczniki());
	
	routeMapMarkerManager.pokazInformacje(grupa, data, czas_opozn_dymkow_mapy_wiad);
}

//------------------------------------------------------------------------------
function hideRoutePointDataWindow(){
	routeMapMarkerManager.ukryjInformacje();
}

//------------------------------------------------------------------------------
function prepareRouteData(markers){
	var data = [];
	
	for(i in markers){
		var marker = markers[i];
		
		if (marker.pobierzDane().typ == "wiadomosc"){
			data[i] = marker.pobierzDane().wiadomosc;
		}
		else {
			data[i] = marker.pobierzDane().adres;
		}
		data[i].typ = marker.pobierzDane().typ;
	}
	
	return tworzOknoDaneTrasy(data);
}

//------------------------------------------------------------------------------
function addressesDateIdSortFunction(a, b){
	if (a.t != b.t){
		return parseInt(a.t) - parseInt(b.t);
	}
	return parseInt(a.id) - parseInt(b.id);
}

//------------------------------------------------------------------------------
function addressesSortFunction(a, b){
	return parseInt(a.kolejn) - parseInt(b.kolejn);
}
