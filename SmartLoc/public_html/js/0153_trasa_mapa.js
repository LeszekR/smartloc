
var kolorTrasyPrzejechanej = "#00FF00";
var kolorTrasyNieprzejechanej = "#FF0000";


var mapaTrasy;
var daneMarkerowTrasy = [];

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
			continue;
		}
			
		var marker = new google.maps.Marker({
			position: pozycja,
			map: mapaTrasy,
			clickable: true,
		});
		graniceMapy.extend(marker.getPosition());
		
		if (wiadomosc.do_kier == "0"){
			marker.setIcon("../graphics/trasa/wiadomosc_kierowca.png");
		}
		else {
			marker.setIcon("../graphics/trasa/wiadomosc_spedytor.png");
		}
			   
		marker.addListener('click', klikniecieMarkeraWiadomosci);
		
		daneMarkerowTrasy[daneMarkerowTrasy.length] = {
			marker: marker,
			typ: "wiadomosc",
			index: w,
			wiadomosc: wiadomosc,
		};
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
			   
		marker.addListener('click', klikniecieMarkeraWiadomosci);
		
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
	
	var widokTrasy = new google.maps.Polyline({
		path: trasa,
		geodesic: true,
		strokeColor: kolorTrasyPrzejechanej,
		strokeOpacity: 1.0,
		strokeWeight: 3
	});

	widokTrasy.setMap(mapaTrasy);	
	
	
	directionsService = new google.maps.DirectionsService();
	
	directionsRenderer = new google.maps.DirectionsRenderer(
		{
			polylineOptions: {
				strokeColor: kolorTrasyNieprzejechanej,
				strokeOpacity: 1.0,
				strokeWeight: 3
			}
		}
	);
	directionsRenderer.setMap(mapaTrasy);
		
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
	
	$(".wiadomosc").mouseenter(wiadomoscMouseEnter);
	$(".wiadomosc").mouseleave(wiadomoscMouseLeave);
}

function klikniecieMarkeraWiadomosci(){
	
}

function klikniecieMarkeraPunktuTrasy(){
	
}

function wiadomoscMouseEnter(){
	var index = $(this).index();
	var ikona = daneMarkerowTrasy[index].marker.getIcon().replace(".png", "_najechana.png");
	daneMarkerowTrasy[index].marker.setIcon(ikona);
}

function wiadomoscMouseLeave(){
	var index = $(this).index();
	var ikona = daneMarkerowTrasy[index].marker.getIcon().replace("_najechana", "");
	daneMarkerowTrasy[index].marker.setIcon(ikona);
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