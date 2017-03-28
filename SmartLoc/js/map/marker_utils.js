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
function zncz(kolor, oznaczenie, gwiazdka, szerokosc, wysokosc){
	if (oznaczenie === undefined){
		oznaczenie = "";
	}
	if (szerokosc === undefined){
		szerokosc = domyslnaSzerokoscZnacznika;
	}
	if (wysokosc === undefined){
		wysokosc = domyslnaWysokoscZnacznika;
	}

	return {
		kolor: kolor, 
		oznaczenie: oznaczenie,
		gwiazdka: gwiazdka,
		szerokosc: szerokosc,
		wysokosc: wysokosc,
	};
}

//------------------------------------------------------------------------------
function znacznikGwiazdka(kolor, gwiazdka, szerokosc, wysokosc){
	if (szerokosc === undefined){
		szerokosc = domyslnaSzerokoscZnacznika;
	}
	if (wysokosc === undefined){
		wysokosc = domyslnaWysokoscZnacznika;
	}

	return {
		kolor: kolor, 
		oznaczenie: "",
		gwiazdka: gwiazdka,
		szerokosc: szerokosc,
		wysokosc: wysokosc,
	};
}

//------------------------------------------------------------------------------
function rozszerzZnacznik(kolor, oznaczenie, gwiazdka, szerokosc, wysokosc, znacznik){
	var dane = {
		kolor: kolor, 
		oznaczenie: oznaczenie,
		gwiazdka: gwiazdka,
		szerokosc: szerokosc,
		wysokosc: wysokosc,
	};
	
	// Przepisanie brakujących danych
	for (klucz in znacznik){
		if (dane[klucz] == undefined){
			dane[klucz] = znacznik[klucz];
		}
	}
	
	return dane;
}

//------------------------------------------------------------------------------
function powiekszZnacznik(szerokosc, wysokosc, znacznik){
	return rozszerzZnacznik(null, null, null, szerokosc, wysokosc, znacznik);
}

//------------------------------------------------------------------------------
// ===> NIEPOTRZEBNA FUNKCJA
function indeksMarkera(markery, marker){
	for(i in markery){
		if (markery[i].marker == marker){
			return i;
		}
	}
	return null;
}

//------------------------------------------------------------------------------
// ===> NIEPOTRZEBNA FUNKCJA
function utworzGrupeMarkerow(mapa, markery, sciezkaIkon){
	return new MarkerClusterer(mapa, markery, {
		imagePath: sciezkaIkon,
		averageCenter: true,
	});
}

//------------------------------------------------------------------------------
// ===> NIEPOTRZEBNA FUNKCJA
function ustawKolorMarkera(marker, kolor){
	var opcje = {
		width: mark_ik_szer,
		height: mark_ik_wys,
		primaryColor: kolor, cornercolor:kolor
	};
	
	var ikona = MapIconMaker.createMarkerIcon(opcje);
		
	marker.setImage(getIcon(kolor).image);
}


