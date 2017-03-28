var routeMap;
var routeMapMarkerManager;

var directionsService;
var routeViewPolyline = null;
var remainingRouteViewPolyline = null;

function showRouteMap(order) {
	if (routeMap == undefined){
		routeMap = utworzMape($("#trasa_mapa"));
		routeMapMarkerManager = new MenedzerZnacznikow(routeMap);
		
		routeMapMarkerManager.sluchajZdarzenia("selected", setRouteMarkerSelection);
		routeMapMarkerManager.sluchajZdarzenia("deselected", unsetRouteMarkerSelection);
		
		routeMapMarkerManager.sluchajZdarzenia("mouseenter", showRoutePointDataWindow, "marker");
		routeMapMarkerManager.sluchajZdarzenia("click", showRoutePointDataWindow, "marker");
		routeMapMarkerManager.sluchajZdarzenia("mouseout", hideRoutePointDataWindow, "marker");
		
		routeMapMarkerManager.sluchajZdarzeniaGrup("mouseenter", showRoutePointsGroupDataWindow);
		routeMapMarkerManager.sluchajZdarzeniaGrup("click", showRoutePointsGroupDataWindow);
		routeMapMarkerManager.sluchajZdarzeniaGrup("mouseout", hideRoutePointDataWindow);
		
		routeMapMarkerManager.utworzGrupe("trasa", znacznikiGrup.trasa);
		
		directionsService = new google.maps.DirectionsService();
	}
	
	drawRoute(order);
	
	centerRouteMap();
	
	$("#wiadom_lista").click(unselectAllMessages);

	dodajAkcjeMapyTrasy();
}

function refreshRouteMap(order, locationsDataDelta) {
	if (!isDeltaEmpty(locationsDataDelta)){
		var addressesList = dane_adr;
		addressesList.sort(addressesDateIdSortFunction);
		
		drawRoutePolyline(addressesList, order);
	}
}

//------------------------------------------------------------------------------
function centerRouteMap(){
	var bounds = new google.maps.LatLngBounds();
	
	for(var w in dane_wiad){
		var message = dane_wiad[w];
		
		var locationId = getMessageLocationId(message);
		if (locationId == null){
			continue;
		}
		
		var location = obiektPozycji(locationId);
		
		if (location == null){
			continue;
		}
		bounds.extend(location);
	}
	
	for(var a in dane_adr){
		var address = dane_adr[a];
				
		var location = obiektLatLng(address);
		if (location == null){			
			continue;
		}
		bounds.extend(location);
	}
	
	for(var i in dane_poz){
		var location = obiektLatLng(dane_poz[i]);
		if (location == null){			
			continue;
		}
		bounds.extend(location);
	}
	
	routeMap.fitBounds(bounds);
}

//------------------------------------------------------------------------------
function drawRoute(order){
	var addressesList = dane_adr;
	addressesList.sort(addressesDateIdSortFunction);
	
	routeMapMarkerManager.usunWszystkie();
	
	drawRoutePolyline(addressesList, order);
	showRouteMarkers(addressesList, order);
}

//------------------------------------------------------------------------------
function showRouteMarkers(addressesList, order){
	/*for(var w in dane_wiad){
		var message = dane_wiad[w];
		newMapMessage(message, w);
	}*/
	
	for(var a in addressesList){
		var address = addressesList[a];
		newRouteAddress(address, a);
	}
	
	routeMapMarkerManager.wycentrujWszystko();
}

//------------------------------------------------------------------------------
function messageSender(message){
	return (message.do_kier == "1" ? "spedytor" : "kierowca");
}

//------------------------------------------------------------------------------
function getMessageStatus(message){
	if (message.c_poz != ""){
		return "przeczytana";
	}
	if (message.o_poz != ""){
		return "odebrana";
	}
	return "nadana";
}

//------------------------------------------------------------------------------
function getAddressType(adres){
	return (adres.zal_rozl == "zal" ? "zaladunek" : "rozladunek");
}

//------------------------------------------------------------------------------
function getAddressStatus(address){
	return (address.status == "t" ? "odwiedzony" : "domyslny");
}

//------------------------------------------------------------------------------
function drawRoutePolyline(addressesList, order){
	if (routeViewPolyline != null){
		routeViewPolyline.setMap(null);
		if (remainingRouteViewPolyline != null){
			remainingRouteViewPolyline.setMap(null);
		}
	}
	
	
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
	for(i in addressesList){
		if (getAddressStatus(addressesList[i]) != "odwiedzony"){
			remainingAddresses[remainingAddresses.length] = addressesList[i];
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
function getMessageLocationId(message){
	if (message.do_kier == "1"){
		if (message.c_poz != ""){
			return message.c_poz;
		}
		if (message.o_poz != ""){
			return message.o_poz;
		}
	}
	return message.n_poz;
}

//------------------------------------------------------------------------------
function setRouteMarkerSelection(marker){
	if (marker.pobierzDane().typ != "wiadomosc"){
		return;
	}
	marker.pobierzElement().addClass("wybrany");
	przewinDoElementu(marker.pobierzElement(), $("#wiadom_lista"));
	routeMapMarkerManager.wycentrujJeden(marker);
}

//------------------------------------------------------------------------------
function unsetRouteMarkerSelection(marker){	
	if (marker.pobierzDane().typ != "wiadomosc"){
		return;
	}
	marker.pobierzElement().removeClass("wybrany");
}

//------------------------------------------------------------------------------
function unselectAllMessages(e){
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
	
	for(var i in markers){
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

//------------------------------------------------------------------------------
function newMapMessage(message, index){
	var locationId = getMessageLocationId(message);
	if (locationId == null){
		return;
	}
	
	var location = obiektPozycji(locationId);
	
	if (location == null){
		return;
	}
		
	var id = "W" + message.id_wiad;
	
	var markerOptions = opcjeZnacznikow.trasa.wiadomosc;
	
	var mainIcon = markerOptions.domyslny;
	var iconSelected = markerOptions.zaznaczony;
		
	var marker = new Znacznik(id, location, routeMap, mainIcon, iconSelected, $($(".wiadomosc>*")[index]));
	
	marker.ustawDane({
		typ: "wiadomosc",
		wiadomosc: message,
	});
		
	routeMapMarkerManager.dodaj(marker);
	routeMapMarkerManager.dodajDoGrupy(marker, "trasa", "wiadomosc");
}

//------------------------------------------------------------------------------
function messageMapUpdate(oldMessage, oldIndex, message, index, modifiedFields){
	routeMapMarkerManager.usun("W" + message.id_wiad);
	newMapMessage(message, index);
}

//------------------------------------------------------------------------------
function newRouteAddress(address, index){
	var location = obiektLatLng(address);
	if (location == null){			
		return;
	}
	
	var typ = (address.zal_rozl == "zal" ? "zaladunek" : "rozladunek");
		
	var id = "A" + address.id;
	
	var markerOptions = opcjeZnacznikow.trasa[getAddressType(address)][getAddressStatus(address)];
	
	var mainIcon = markerOptions.domyslny;
	var iconSelected = markerOptions.zaznaczony;
	
	var marker = new Znacznik(id, location, routeMap, mainIcon, iconSelected, null);
	
	marker.ustawDane({
		typ: typ,
		adres: address,
	});
		
	routeMapMarkerManager.dodaj(marker);
	routeMapMarkerManager.dodajDoGrupy(marker, "trasa", typ);
}

//------------------------------------------------------------------------------
function routeAddressUpdate(oldAddress, oldIndex, address, index, modifiedFields){
	routeMapMarkerManager.usun("A" + address.id);
	newRouteAddress(address, index);
}
