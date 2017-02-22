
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
	if (pozycja == null){
		return null;
	}
	return obiektLatLng(pozycja);
}

//------------------------------------------------------------------------------
function obiektLatLng(obiekt){
	if (obiekt.x !== undefined){
		var lat = obiekt.y;
		var lng = obiekt.x;
		
		if (lat === undefined || lng === undefined || lat === "" || lng === ""){
			return null;
		}
		
		lat = parseFloat(lat.replace(",", "."));
		lng = parseFloat(lng.replace(",", "."));
		
		return {"lat": lat, "lng": lng};
	}
	
	var lat = obiekt.lat;
	var lng = obiekt.lng;
	
	if (typeof lat === "function"){
		lat = lat();
		lng = lng();
	}
	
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

//------------------------------------------------------------------------------
function moznaPrzewinac(elem){
	return $(elem).get(0).scrollHeight > $(elem).height();
}

//------------------------------------------------------------------------------
function czyWidocznyNaEkranie(element, rodzic){	
    var goraWidoku = 0;
    var dolWidoku = $(rodzic).height();
    
    if ($(element).offset() == null){
		return true;
	}

    var goraElementu = $(element).offset().top;
    var dolElementu = goraElementu + $(element).height();
	
    return ((dolElementu <= dolWidoku) && (goraElementu >= goraWidoku));
}

//------------------------------------------------------------------------------
function przewinDoElementu(element, rodzic){
	if (!czyWidocznyNaEkranie(element, rodzic)){
    		var goraWidoku = $(rodzic).offset().top;
    		var dolWidoku = goraWidoku + $(rodzic).height();

   		var goraElementu = $(element).offset().top;
  		var dolElementu = goraElementu + $(element).height();
	
		var srodekWidoku = (dolWidoku + goraWidoku) / 2;
		var srodekElementu = (dolElementu + goraElementu) / 2
		var przewiniecie = srodekElementu - srodekWidoku;
		
		$(rodzic).get(0).scrollTop += przewiniecie;
		//$(element).get(0).scrollIntoView();
	}
}
	
//==============================================================================

//------------------------------------------------------------------------------
function stworzIkoneZnacznika(dane){
	if (dane.link === undefined){
		var oznaczenie = dane.oznaczenie;
		if (oznaczenie == null){
			oznaczenie = "";
		}
		var kolor = dane.kolor.replace("#", "");
		var gwiazdka = dane.gwiazdka;
		
		if (gwiazdka != null){
			gwiazdka = gwiazdka.replace("#", "");
		
			return "https://chart.googleapis.com/chart?chst=d_map_xpin_letter&chld=pin_star|" + oznaczenie + "|" + kolor + "|000000|" + gwiazdka
		}
		else {
			return "https://chart.googleapis.com/chart?chst=d_map_pin_letter&chld=" + oznaczenie + "|" + kolor
		}
	}
	
	return dane.link;
}

//------------------------------------------------------------------------------
function metryNaPixel(lat, zoom){
	return 156543.03392 * Math.cos(lat * Math.PI / 180) / Math.pow(2, zoom)
}

//------------------------------------------------------------------------------
function nowyDymekInformacji(){
	var element = $(document.createElement("div"));
	element.css("position", "absolute");
	element.addClass("dymekInformacji");
	element.addClass("ukryj");
	return element;
}

//------------------------------------------------------------------------------
function odlegloscM(latlng1, latlng2) {
	latlng1 = obiektLatLng(latlng1);
	latlng2 = obiektLatLng(latlng2);
	
	var promienRownika = 6378.1370;
	var _d2r = (Math.PI / 180.0);

    var dlng = (latlng2.lng - latlng1.lng) * _d2r;
    var dlat = (latlng2.lat - latlng1.lat) * _d2r;
    var a = Math.pow(Math.sin(dlat / 2.0), 2.0) + Math.cos(latlng1.lat * _d2r) * Math.cos(latlng2.lat * _d2r) * Math.pow(Math.sin(dlng / 2.0), 2.0);
    var c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
    var d = promienRownika * c;

    return d * 1000;
};

//------------------------------------------------------------------------------
// Czas w minutach, odleglosc w kilometrach - ile kierowca będzie jechał wliczając w to przerwy itp?
function czasJazdyKierowcy(czas, odleglosc){
	var przerwy = Math.floor(czas / (4 * 60));
	
	czas += przerwy * 1 * 60; // Co 4 godzin jazdy przerwa 1 godzina. Trzeba zmienić
	
	return czas;
}
