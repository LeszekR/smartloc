
// Moze byc tylko jeden na mape!
var menedzeryZnacznikow = {};

function MenedzerZnacznikow(mapa){
	// Przepisanie danych
	this.mapa = mapa;
	
	// Inicjalizacja danych
	this.znaczniki = [];
	this.grupy = {};
	this.grupyZnacznikow = {};
	
	this.sluchajacyZaznaczenia = [];
	this.sluchajacyOdznaczenia = [];
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.dodaj = function(znacznik){
	this.znaczniki[this.znaczniki.length] = znacznik;
		
	(function(menedzerZnacznikow){
		znacznik.sluchajZdarzenia("click", function(){
			var element = this;
			var znacznik = menedzerZnacznikow.pobierzZnacznik(element);
			menedzerZnacznikow.zaznaczWybrane([znacznik]);
		});
	})(this);
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.dodajDoGrupy = function(znacznik_, grupa){
	var znacznik = this.pobierzZnacznik(znacznik_);
	
	if (znacznik == null || this.grupy[grupa] == undefined){
		return false;
	}
	
	this.grupy[grupa].addMarker(znacznik.pobierzZnacznik());
	this.grupyZnacznikow[znacznik.pobierzId()] = grupa;
	
	return true;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.usunZGrupy = function(znacznik, grupa){
	var znacznik = this.pobierzZnacznik(znacznik);
	
	if (znacznik == null || this.grupy[grupa] == undefined){
		return false;
	}
	
	this.grupy[grupa].removeMarker(znacznik.pobierzZnacznik());
	delete this.grupyZnacznikow[znacznik.pobierzId()];
	znacznik.ustawWidocznosc(true);
	
	return true;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.utworzGrupe = function(id, sciezkaIkon){
	this.grupy[id] = new MarkerClusterer(this.mapa, [], {
		imagePath: sciezkaIkon,
		averageCenter: true,
	});
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.usun = function(znacznik){
	var indeks = this.pobierzIndeksZnacznika(id);
	if (indeks == null){
		return false;
	}
	
	this.znaczniki[indeks].pobierzZnacznik().setMap(null);
	
	for(i = indeks; i < this.znaczniki.length - 1; i++){
		this.znaczniki[i] = this.znaczniki[i + 1];
	}
	
	if (this.grupyZnacznikow[znacznik.pobierzId()] !== undefined){
		this.grupyZnacznikow[znacznik.pobierzId()].removeMarker(znacznik.pobierzZnacznik());
	}
	
	return true;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.usunWsystkie = function(znacznik){
	for(i in this.znaczniki){
		var znacznik = this.znaczniki[id];
	
		if (this.grupyZnacznikow[znacznik.pobierzId()] !== undefined){
			this.grupyZnacznikow[znacznik.pobierzId()].removeMarker(znacznik.pobierzZnacznik());
		}
		
		znacznik.pobierzZnacznik().setMap(null);
	}
	
	return true;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.pobierzZnacznik = function(znacznik){
	var indeks = this.pobierzIndeksZnacznika(znacznik);
	if (indeks == null){
		return null;
	}
	return this.znaczniki[indeks];
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.pobierzIndeksZnacznika = function(znacznik){
	for(i in this.znaczniki){
		if (this.znaczniki[i] == znacznik){
			return i;
		}
		if (this.znaczniki[i].pobierzId() == znacznik){
			return i;
		}
		if (this.znaczniki[i].pobierzZnacznik() == znacznik){
			return i;
		}
		if ($(this.znaczniki[i].pobierzElement()).is(znacznik)){
			return i;
		}
	}
	return null;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.zaznaczWybrane = function(wybrane){
	var indeksy = [];
	
	for(i in wybrane){
		indeksy[indeksy.length] = this.pobierzIndeksZnacznika(wybrane[i]);
	}

	for(i in this.znaczniki){
		var znacznik = this.znaczniki[i];
		
		if (indeksy.indexOf(i) >= 0){
			znacznik.ustawZaznaczenie(true);
			this.powiadomZaznaczenie(znacznik);
		}
		else {
			if (znacznik.czyZaznaczony()){
				znacznik.ustawZaznaczenie(false);
				this.powiadomOdznaczenie(znacznik);
			}
		}
	}
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.odznaczWszystko = function(wybrane){
	for(i in this.znaczniki){
		var znacznik = this.znaczniki[i];
		if (znacznik.czyZaznaczony()){
			znacznik.ustawZaznaczenie(false);
			this.powiadomOdznaczenie(znacznik);
		}
	}
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.naZaznaczenie = function(funkcja){
	this.sluchajacyZaznaczenia[this.sluchajacyZaznaczenia.length] = funkcja;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.powiadomZaznaczenie = function(znacznik){
	for(i in this.sluchajacyZaznaczenia){
		this.sluchajacyZaznaczenia[i](znacznik);
	}
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.naOdznaczenie = function(funkcja){
	this.sluchajacyOdznaczenia[this.sluchajacyOdznaczenia.length] = funkcja;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.powiadomOdznaczenie = function(znacznik){
	for(i in this.sluchajacyOdznaczenia){
		this.sluchajacyOdznaczenia[i](znacznik);
	}
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.wycentrujWszystko = function(){
	var graniceMapy = new google.maps.LatLngBounds();
	
	for(i in this.znaczniki){
		graniceMapy.extend(this.znaczniki[i].pobierzPozycje());
	}
	
	this.mapa.fitBounds(graniceMapy);
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.wycentrujJeden = function(marker){
	var znacznik = pobierzZnacznik(znacznik);
	
	if (!this.mapa.getBounds().contains(znacznik.pobierzPozycje())){
		this.mapa.setCenter(marker.getPosition());
	}
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.pobierzZaznaczone = function(){
	var wynik = [];
	
	for(i in this.znaczniki){
		var znacznik = this.znaczniki[i];
		if (znacznik.czyZaznaczony()){
			wynik[wynik.length] = znacznik;
		}
	}
	
	return wynik;
}





