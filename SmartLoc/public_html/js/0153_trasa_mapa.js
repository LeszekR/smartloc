
var mapaTrasy;
var daneMarkerowTrasy = [];
var zaznaczonaWiadomosc = null;

var directionsService;
var directionsRenderer;
var widokTrasy;

function pokazMapeTrasy(zlecenie) {
	$("#samoch_mapa").css('display', 'none');
	$("#trasa_mapa").css('display', 'block');
	if (mapaTrasy == undefined){
		var mapaOpcje2 = {
			center: new google.maps.LatLng(51.508742, -0.120850), // Bez znaczenia, i tak potem jest fitBounds
			zoom: 8,
			mapTypeId: google.maps.MapTypeId.ROADMAP,
			panControl: true,
			zoomControl: true,
			mapTypeControl: true,
			scaleControl: true,
			streetViewControl: true,
			overviewMapControl: true,
			rotateControl: true
		};
		
		mapaTrasy = new google.maps.Map($("#trasa_mapa").get(0), mapaOpcje2);
		
		directionsService = new google.maps.DirectionsService();
		
		directionsRenderer = new google.maps.DirectionsRenderer(
			{
				polylineOptions: {
					strokeColor: kolorTrasyNieprzejechanej,
					strokeOpacity: nieprzezroczystoscTrasyNieprzejechanej,
					strokeWeight: gruboscTrasyNieprzejechanej
				}
			}
		);
		directionsRenderer.setMap(mapaTrasy);
	}
	
	var pozycje = dajHistoriePozycji(zlecenie);
	
	daneMarkerowTrasy = [];
	var graniceMapy = new google.maps.LatLngBounds();
	
    wiadomosci = dajWiadomosci(zlecenie);
	for(w in wiadomosci){
		var wiadomosc = wiadomosci[w];
		
		var idPozycji = null;
		if (wiadomosc.c_poz != ""){
			idPozycji = wiadomosc.c_poz;
		}
		else {
			if (wiadomosc.o_poz != ""){
				idPozycji = wiadomosc.o_poz;
			}
			else {
				if (wiadomosc.n_poz != ""){
					idPozycji = wiadomosc.n_poz;
				}
				else {
					continue;
				}
			}
		}
		
		var pozycja = obiektPozycji(zlecenie, idPozycji, pozycje);
		if (pozycja == null){
			daneMarkerowTrasy[daneMarkerowTrasy.length] = {
				marker: null,
				typ: "wiadomosc",
				index: w,
				wiadomosc: wiadomosc,
				najechany: false,
				zaznaczony: false,
			};
			
			continue;
		}
			
		var marker = new google.maps.Marker({
			position: pozycja,
			map: mapaTrasy,
			clickable: true,
		});
		graniceMapy.extend(marker.getPosition());
					   
		marker.addListener('click', klikniecieMarkeraWiadomosci);
		
		dane = {
			marker: marker,
			typ: "wiadomosc",
			index: w,
			wiadomosc: wiadomosc,
			najechany: false,
			zaznaczony: false,
			element: $($("wiadomosc")[w]),
		};
		
		aktualizujIkoneWiadomosci(dane);
		
		daneMarkerowTrasy[daneMarkerowTrasy.length] = dane;
	}
	
	if (widokTrasy != null){
		for(i in daneMarkerowTrasy){
			daneMarkerowTrasy[i].marker.setMap(null);
		}
		directionsRenderer.setMap(null);
		widokTrasy.setMap(null);
	}

    adresy = dajAdresyZlecenia(zlecenie);
	
    adresy.sort(sortujDataIId);
	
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
		
		daneMarkerowTrasy[daneMarkerowTrasy.length] = {
			marker: marker,
			typ: "punktTrasy",
			index: a,
			adres: adres,
		};
	}
	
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
		strokeColor: kolorTrasyPrzejechanej,
		strokeOpacity: nieprzezroczystoscTrasyPrzejechanej,
		strokeWeight: gruboscTrasyPrzejechanej
	});

	widokTrasy.setMap(mapaTrasy);	
	
		
	var dane = {
		origin: obiektLatLng(prawidlowePozycje[prawidlowePozycje.length - 1]),
		destination: obiektLatLng(adresy[adresy.length - 1]),
		travelMode: 'DRIVING'
	};
	console.log(dane);
	directionsService.route(dane, function(result, status) {
		directionsRenderer.setDirections(result);
	});
	
	
	graniceMapy.extend(marker.getPosition());
	mapaTrasy.fitBounds(graniceMapy);
	
	$(".wiadomosc").click(klikniecieWiadomosci);
	$(".wiadomosc").mouseenter(wiadomoscMouseEnter);
	$(".wiadomosc").mouseleave(wiadomoscMouseLeave);
}

function klikniecieMarkeraWiadomosci(){
	var index;
	for(i in daneMarkerowTrasy){
		if (daneMarkerowTrasy[i].marker == this){
			index = i;
		}
	}
	if (index == undefined){
		return;
	}
	
	if(zaznaczonaWiadomosc != null){
		daneMarkerowTrasy[zaznaczonaWiadomosc].zaznaczony = false;
		aktualizujIkoneWiadomosci(daneMarkerowTrasy[zaznaczonaWiadomosc]);
	}
	daneMarkerowTrasy[index].zaznaczony = true;
	zaznaczonaWiadomosc = index;
	
	$(".wiadomosc.wybrany").removeClass("wybrany");	
	daneMarkerowTrasy[index].element.addClass("wybrany");
	
	aktualizujIkoneWiadomosci(daneMarkerowTrasy[index]);
}

function klikniecieMarkeraPunktuTrasy(){
}

function klikniecieWiadomosci(){
	var index = $(this).index();
	
	if (daneMarkerowTrasy[index].marker == null){
		return;
	}
	
	if(zaznaczonaWiadomosc != null){
		daneMarkerowTrasy[zaznaczonaWiadomosc].zaznaczony = false;
		aktualizujIkoneWiadomosci(daneMarkerowTrasy[zaznaczonaWiadomosc]);
	}
	daneMarkerowTrasy[index].zaznaczony = true;
	zaznaczonaWiadomosc = index;
	
	$(".wiadomosc.wybrany").removeClass("wybrany");	
	$(this).addClass("wybrany");
	
	var marker = daneMarkerowTrasy[index].marker;
	if (!mapaTrasy.getBounds().contains(marker.getPosition())){
		mapaTrasy.setCenter(marker.getPosition());
		mapaTrasy.setZoom(mapaTrasy_zoomNaWiadomosc);
	}
	
	aktualizujIkoneWiadomosci(daneMarkerowTrasy[index]);
}

function wiadomoscMouseEnter(){
	var index = $(this).index();
	
	if (daneMarkerowTrasy[index].marker == null){
		return;
	}
	
	daneMarkerowTrasy[index].najechany = true;
	aktualizujIkoneWiadomosci(daneMarkerowTrasy[index]);
}

function wiadomoscMouseLeave(){
	var index = $(this).index();
	
	if (daneMarkerowTrasy[index].marker == null){
		return;
	}
	
	daneMarkerowTrasy[index].najechany = false;
	aktualizujIkoneWiadomosci(daneMarkerowTrasy[index]);
}

function aktualizujIkoneWiadomosci(dane){
	var symbol = "wiadomosc_";
	if (dane.do_kier = "0"){
		symbol += "kierowca";
	}
	else {
		symbol += "spedytor";
	}
	if (dane.zaznaczony){
		symbol += "_zaznaczona";
	}
	else {
		if (dane.najechany){
			symbol += "_najechana";
		}
	}
	
	dane.marker.setIcon("../graphics/trasa/" + symbol + ".png");
}

function obiektPozycji(zlecenie, idPozycji, pozycje){
	var pozycja = dajPozycje(zlecenie, idPozycji, pozycje);
	return obiektLatLng(pozycja);
}

function obiektLatLng(obiekt){	
	var lat = obiekt.y;
	var lng = obiekt.x;
	
	if (lat === undefined || lng === undefined || lat === "" || lng === ""){
		return null;
	}
	
	lat = parseFloat(lat.replace(",", "."));
	lng = parseFloat(lng.replace(",", "."));
	
	return {"lat": lat, "lng": lng};
}

function sortujDataIId(a, b){
	if (a.t != b.t){
		return parseInt(a.t) - parseInt(b.t);
	}
	return parseInt(a.id) - parseInt(b.id);
}