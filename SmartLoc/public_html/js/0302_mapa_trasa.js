var mapaTrasy;
var daneMarkerowTrasy = [];
var zaznaczonaWiadomosc = null;

var directionsService;
var directionsRenderer;
var widokTrasy = null;

var grupaWiadomosci;
var grupaZaladunki;
var grupaRozladunki;

function pokazMapeTrasy(zlecenie) {
	$("#samoch_mapa").css('display', 'none');
	$("#trasa_mapa").css('display', 'block');
	
	if (mapaTrasy == undefined){
		mapaTrasy = utworzMape($("#trasa_mapa"));
		
		directionsService = new google.maps.DirectionsService();
		
		directionsRenderer = new google.maps.DirectionsRenderer(
			{
				polylineOptions: {
					strokeColor: trasaNiePrzejKolor,
					strokeOpacity: trasaNiePrzejPrzezrocz,
					strokeWeight: trasaNiePrzejGrubosc
				}
			}
		);
		directionsRenderer.setMap(mapaTrasy);
	}
	
	narysujTrase(zlecenie);
	
	
	$(".wiadomosc").click(klikniecieWiadomosci);
	$("#wiadom_lista").click(wylaczZaznaczenie);
}

//------------------------------------------------------------------------------
function zresetujMapeTrasy(){
	if (widokTrasy != null){
		for(i in daneMarkerowTrasy){
			daneMarkerowTrasy[i].marker.setMap(null);
		}
		directionsRenderer.setMap(null);
		widokTrasy.setMap(null);
		
		grupaWiadomosci.clearMarkers();
		grupaZaladunki.clearMarkers();
		grupaRozladunki.clearMarkers();
	}
}

//------------------------------------------------------------------------------
function narysujTrase(zlecenie){
	var pozycje = dajHistoriePozycji(zlecenie);
	
	zresetujMapeTrasy();
	
	grupaWiadomosci = utworzGrupeMarkerow(mapaTrasy, [], "../graphics/trasa/grupy/wiadomosci/grupa_");
	grupaZaladunki = utworzGrupeMarkerow(mapaTrasy, [], "../graphics/trasa/grupy/zaladunki/grupa_");
	grupaRozladunki = utworzGrupeMarkerow(mapaTrasy, [], "../graphics/trasa/grupy/rozladunki/grupa_");
	
	narysujPunktyTrasy(pozycje, zlecenie);
	narysujPrzebiegTrasy(pozycje, zlecenie);
}

//------------------------------------------------------------------------------
function narysujPunktyTrasy(pozycje, zlecenie){
	daneMarkerowTrasy = [];
	var graniceMapy = new google.maps.LatLngBounds();
	
	wiadomosci = dajWiadomosci(zlecenie);
	for(w in wiadomosci){
		var wiadomosc = wiadomosci[w];
		
		var idPozycji = idOstatniejPozycjiWiad(wiadomosc);
		if (idPozycji == null){
			continue;
		}
		
		var pozycja = obiektPozycji(idPozycji);
		
		if (pozycja == null){
			daneMarkerowTrasy[daneMarkerowTrasy.length] = daneMarkeraWiad(null, w, wiadomosc);
			continue;
		}
			
		var marker = new google.maps.Marker({
			position: pozycja,
			map: mapaTrasy,
			clickable: true,
		});
		marker.addListener('click', klikniecieMarkeraWiadomosci);
		graniceMapy.extend(marker.getPosition());
		grupaWiadomosci.addMarker(marker);
		
		dane = daneMarkeraWiad(marker, w, wiadomosc);
		
		aktualizujIkoneWiadomosci(dane);
		
		daneMarkerowTrasy[daneMarkerowTrasy.length] = dane;
	}

	adresy = dajAdresyZlecenia(zlecenie);
	
	adresy.sort(sortujDataId);
	
	for(a in adresy){
		var adres = adresy[a];
				
		var pozycja = obiektLatLng(adres);
		if (pozycja == null){			
			continue;
		}
			
		var marker = new google.maps.Marker({
			position: pozycja,
			map: mapaTrasy,
			clickable: true,
		});
		graniceMapy.extend(marker.getPosition());
		
		if (adres.zal_rozl == "zal"){
			marker.setIcon("../graphics/trasa/zaladunek.png");
			grupaZaladunki.addMarker(marker);
		}
		else {
			marker.setIcon("../graphics/trasa/rozladunek.png");
			grupaRozladunki.addMarker(marker);
		}
			   
		marker.addListener('click', klikniecieMarkeraPunktuTrasy);
		
		daneMarkerowTrasy[daneMarkerowTrasy.length] = daneMarkeraPunktuTrasy(marker, a, adres);
	}
	
	mapaTrasy.fitBounds(graniceMapy);
}

//------------------------------------------------------------------------------
function narysujPrzebiegTrasy(pozycje, zlecenie){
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
	
	var dane = {
		origin: obiektLatLng(prawidlowePozycje[prawidlowePozycje.length - 1]),
		destination: obiektLatLng(adresy[adresy.length - 1]),
		travelMode: 'DRIVING'
	};
	
	directionsService.route(dane, function(result, status) {
		directionsRenderer.setDirections(result);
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
function klikniecieMarkeraWiadomosci(){
	var index = indeksMarkera(daneMarkerowTrasy, this);
	
	zmienWybranaWiadomosc(index);
}

//------------------------------------------------------------------------------
function klikniecieWiadomosci(){
	var index = $(this).index();
	
	zmienWybranaWiadomosc(index);
}

//------------------------------------------------------------------------------
function zmienWybranaWiadomosc(index){
	if (index == null || daneMarkerowTrasy[index].marker == null){
		return;
	}
	
	if(zaznaczonaWiadomosc != null){
		var daneZazn = daneMarkerowTrasy[zaznaczonaWiadomosc];
		
		daneZazn.zaznaczony = false;
		aktualizujIkoneWiadomosci(daneZazn);
		grupaWiadomosci.addMarker(daneZazn.marker);
	}
	
	var dane = daneMarkerowTrasy[index];
	
	dane.zaznaczony = true;
	zaznaczonaWiadomosc = index;
	
	$(".wiadomosc.wybrany").removeClass("wybrany");	
	dane.element.addClass("wybrany");
	
	var marker = dane.marker;
	
	grupaWiadomosci.removeMarker(marker);
	marker.setMap(mapaTrasy); // Nie chciałem usuwać z mapy, ale MarkerClusterer wie lepiej....
	
	if (!mapaTrasy.getBounds().contains(marker.getPosition())){
		mapaTrasy.setCenter(marker.getPosition());
		mapaTrasy.setZoom(mapaTrasy_zoomNaWiadomosc);
	}
	
	aktualizujIkoneWiadomosci(dane);
}

//------------------------------------------------------------------------------
function wylaczZaznaczenie(e){
	if ($(e.target).is("#wiadom_lista")){
		if(zaznaczonaWiadomosc != null){
			var dane = daneMarkerowTrasy[zaznaczonaWiadomosc];
			
			$(".wiadomosc.wybrany").removeClass("wybrany");
			dane.zaznaczony = false;
			aktualizujIkoneWiadomosci(dane);
			
			grupaWiadomosci.addMarker(dane.marker);
			
			zaznaczonaWiadomosc = null;
		}
	}
}

//------------------------------------------------------------------------------
function klikniecieMarkeraPunktuTrasy(){
}

//------------------------------------------------------------------------------
function aktualizujIkoneWiadomosci(dane){
	var symbol = "wiad_";
	if (dane.do_kier = "0"){
		symbol += "kier";
	}
	else {
		symbol += "sped";
	}
	if (dane.zaznaczony){
		symbol += "_zazn";
	}
	
	dane.marker.setIcon("../graphics/trasa/" + symbol + ".png");
}

//------------------------------------------------------------------------------
function daneMarkeraWiad(marker, index, wiadomosc){
	return {
		marker: marker,
		typ: "wiadomosc",
		index: index,
		wiadomosc: wiadomosc,
		zaznaczony: false,
		element: $($(".wiadomosc")[w]),
	};
}

//------------------------------------------------------------------------------
function daneMarkeraPunktuTrasy(marker, index, adres){
	return {
		marker: marker,
		typ: "punktTrasy",
		index: index,
		adres: adres,
	};
}

//------------------------------------------------------------------------------
function sortujDataId(a, b){
	if (a.t != b.t){
		return parseInt(a.t) - parseInt(b.t);
	}
	return parseInt(a.id) - parseInt(b.id);
}