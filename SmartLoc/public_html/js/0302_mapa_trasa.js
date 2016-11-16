
var mapaTrasy;
var daneMarkerowTrasy = [];
var zaznaczonaWiadomosc = null;

var directionsService;
var directionsRenderer;
var widokTrasy = null;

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
	}
}

//------------------------------------------------------------------------------
function narysujTrase(zlecenie){
	var pozycje = dajHistoriePozycji(zlecenie);
	
	zresetujMapeTrasy();
	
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
		}
		else {
			marker.setIcon("../graphics/trasa/rozladunek.png");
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
		daneMarkerowTrasy[zaznaczonaWiadomosc].zaznaczony = false;
		aktualizujIkoneWiadomosci(daneMarkerowTrasy[zaznaczonaWiadomosc]);
	}
	daneMarkerowTrasy[index].zaznaczony = true;
	zaznaczonaWiadomosc = index;
	
	$(".wiadomosc.wybrany").removeClass("wybrany");	
	daneMarkerowTrasy[zaznaczonaWiadomosc].element.addClass("wybrany");
	
	var marker = daneMarkerowTrasy[index].marker;
	if (!mapaTrasy.getBounds().contains(marker.getPosition())){
		mapaTrasy.setCenter(marker.getPosition());
		mapaTrasy.setZoom(mapaTrasy_zoomNaWiadomosc);
	}
	
	aktualizujIkoneWiadomosci(daneMarkerowTrasy[index]);
}

//------------------------------------------------------------------------------
function wylaczZaznaczenie(e){
	if ($(e.target).is("#wiadom_lista")){
		if(zaznaczonaWiadomosc != null){
			$(".wiadomosc.wybrany").removeClass("wybrany");
			daneMarkerowTrasy[zaznaczonaWiadomosc].zaznaczony = false;
			aktualizujIkoneWiadomosci(daneMarkerowTrasy[zaznaczonaWiadomosc]);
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
	else {
		if (dane.najechany){
			symbol += "_hover";
		}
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
		najechany: false,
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