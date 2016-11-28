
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

    var goraElementu = $(element).offset().top;
    var dolElementu = goraElementu + $(element).height();
	
    return ((dolElementu <= dolWidoku) && (goraElementu >= goraWidoku));
}

//------------------------------------------------------------------------------
function przewinDoElementu(element, rodzic){
	if (!czyWidocznyNaEkranie(element, rodzic)){
		$(element).get(0).scrollIntoView();
	}
}
	
//==============================================================================

var licznikPokazaniaDanych;

//------------------------------------------------------------------------------
function pokazDaneZOpoznieniem(mapa, znacznik, okno, opoznienie){
	clearTimeout(licznikPokazaniaDanych);
	licznikPokazaniaDanych = setTimeout(function(){
		okno.open(mapa, znacznik);
	}, opoznienie);
}

//------------------------------------------------------------------------------
function anulujPokazanieDanych(){
	clearTimeout(licznikPokazaniaDanych);
}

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
function latLngNaMetry(latlng){
	latlng = obiektLatLng(latlng);
	return {
		x: 111e3 * Math.cos(latlng.lat) * latlng.lng,
		y: 110e3 * latlng.lat
	};
}


function metryNaPixel(lat, zoom){
	return 156543.03392 * Math.cos(lat * Math.PI / 180) / Math.pow(2, zoom)
}

