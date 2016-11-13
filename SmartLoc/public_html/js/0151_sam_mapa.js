
var mapa;
var markery = [];
var zbiorMarkerow;

function pokazMapeSamochodow() {	
	var mapaElement = $("#samoch_mapa");
	
	var mapaOpcje = {
		center: new google.maps.LatLng(51.508742, -0.120850), //- Bez znaczenia, i tak potem jest fitBounds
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
	
	mapa = new google.maps.Map(mapaElement.get(0), mapaOpcje);
	
	markery = [];
	
    for (i in dane_sam){
		var samochod = dane_sam[i];
		
		var pozycja = samochodLatLng(samochod);
		if (pozycja == null){
			continue;
		}
		
        var marker = new google.maps.Marker({
			position: pozycja,
			map: mapa
        });
		markery[markery.length] = {
			marker: marker,
			samochod: samochod,
			rekordTabeli: $("#samoch_lista_tab_body tr")[i],
		};
	}
	
	pokazSamochodyNaMapie(false);
}

function odswiezMapeSamochodow(){
	if ($("input[type=checkbox]:checked", this).length == 0){
		pokazSamochodyNaMapie(dane_sam);
	}
	else {
		pokazSamochodyNaMapie(true);
	}
}

function pokazSamochodyNaMapie(filtruj){
	var graniceMapy = new google.maps.LatLngBounds();
	
	var ilosc = 0;
	
	var listaAktywnychMarkerow = [];
	
    for (i in markery){
		var marker = markery[i].marker;
		var zaznaczony = $("input[type=checkbox]", markery[i].rekordTabeli).prop("checked");
		
		if (!filtruj || zaznaczony){
			graniceMapy.extend(marker.getPosition());
			marker.setMap(mapa);
			listaAktywnychMarkerow[listaAktywnychMarkerow.length] = markery[i].marker;
			ilosc++;
		}
		else {
			marker.setMap(null);
		}
	}
	
	console.log(ilosc);
	
	if (ilosc == 0){
		for (i in markery){
			var marker = markery[i].marker;
			var zaznaczony = $("input[type=checkbox]", markery[i].rekordTabeli).prop("checked");
			
			graniceMapy.extend(marker.getPosition());
			marker.setMap(mapa);
			listaAktywnychMarkerow[listaAktywnychMarkerow.length] = markery[i].marker;
		}
	}
	
	if (zbiorMarkerow !== undefined){
		zbiorMarkerow.clearMarkers();
	}
	zbiorMarkerow = new MarkerClusterer(mapa, listaAktywnychMarkerow,
		{imagePath: 'https://developers.google.com/maps/documentation/javascript/examples/markerclusterer/m'});

	
	mapa.fitBounds(graniceMapy);
}

function pokazMapeTrasy(zlecenie) {	
}

function samochodObiektLatLng(samochod){
	var pozycja = samochodLatLng(samochod);
	return new google.maps.LatLng(pozycja.lat, pozycja.lng);
}

function samochodLatLng(samochod){
	var lat = samochod.ost_poz_x;
	var lng = samochod.ost_poz_y;
	
	if (lat === undefined || lng === undefined){
		return null;
	}
	
	lat = parseFloat(lat.replace(",", "."));
	lng = parseFloat(lng.replace(",", "."));
	
	return {"lat": lat, "lng": lng};
}