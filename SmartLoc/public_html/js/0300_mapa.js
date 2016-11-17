
function utworzMape(kontener){	
	var mapaOpcje = {
		center: new google.maps.LatLng(51.508742, -0.120850), // Londyn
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
	
	return new google.maps.Map(kontener.get(0), mapaOpcje);
}

//------------------------------------------------------------------------------
function obiektPozycji(idPozycji){
	var pozycja = dajPozycje(idPozycji);
	return obiektLatLng(pozycja);
}

//------------------------------------------------------------------------------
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

//------------------------------------------------------------------------------
function indeksMarkera(markery, marker){
	for(i in markery){
		if (markery[i].marker == marker){
			return i;
		}
	}
	return null;
}

//------------------------------------------------------------------------------
function utworzGrupeMarkerow(mapa, markery, sciezkaIkon){
	return new MarkerClusterer(mapa, markery, {
		imagePath: sciezkaIkon,
		averageCenter: true,
	});
}

//------------------------------------------------------------------------------
function ustawKolorMarkera(marker, kolor){
	var opcje = {
		width: mark_ik_szer,
		height: mark_ik_wys,
		primaryColor: kolor, cornercolor:kolor
	};
	
	var ikona = MapIconMaker.createMarkerIcon(opcje);
		
	marker.setImage(getIcon(kolor).image);
}