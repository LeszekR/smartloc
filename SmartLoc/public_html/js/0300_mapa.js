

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