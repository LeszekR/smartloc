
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

<<<<<<< HEAD
//------------------------------------------------------------------------------
function tworzMapeTrasy() {

    if (mapaTrasy == undefined) {

        var mapaOpcje2 = {
            center: new google.maps.LatLng(51.508742, -0.120850),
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
                        strokeColor: trasaNiePrzejKolor,
                        strokeWeight: trasaNiePrzejGrubosc,
                        strokeOpacity: trasaNiePrzejPrzezrocz
                    }
                }
        );
        directionsRenderer.setMap(mapaTrasy);

    }
=======
function obiektPozycji(zlecenie, idPozycji, pozycje){
	var pozycja = dajPozycje(idPozycji, pozycje);
	return obiektLatLng(pozycja);
>>>>>>> 971580746d76f14420b95e499505c821a0178bfc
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