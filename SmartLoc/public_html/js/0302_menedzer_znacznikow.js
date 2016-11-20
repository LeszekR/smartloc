
function MenedzerZnacznikow(mapa){
	// Przepisanie danych
	this.mapa = mapa;
	
	// Inicjalizacja danych
	this.znaczniki = [];
	this.grupy = {};
	this.grupyZnacznikow = {};
	
	this.sluchajacyZaznaczenia = [];
	this.sluchajacyOdznaczenia = [];
	
	// {zdarzenie: "", rodzaj: "", funkcja: "", funkcjaPriv: ""}
	// funkcjaPriv ma za zadanie wywołać funkcję
	this.sluchacze = [];

	this.sluchajZdarzenia("click", function(znacznik, menedzerZnacznikow){
		menedzerZnacznikow.zaznaczWybrane([znacznik]);
	}, "oba");
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.dodaj = function(znacznik){
	this.znaczniki[this.znaczniki.length] = znacznik;
	
	for(i in this.sluchacze){
		var sluchacz = this.sluchacze[i];
		
		var zdarzenie = sluchacz.zdarzenie;
		var funkcjaPriv = sluchacz.funkcjaPriv;
		var rodzaj = sluchacz.rodzaj;
		
		znacznik.sluchajZdarzenia(zdarzenie, funkcjaPriv, rodzaj);
	}

	/*(function(menedzerZnacznikow){
		znacznik.sluchajZdarzenia("click", function(){
			var element = this;
			var znacznik = menedzerZnacznikow.pobierzZnacznik(element);
			menedzerZnacznikow.zaznaczWybrane([znacznik]);
		});
	})(this);*/
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.dodajDoGrupy = function(znacznik, grupa){
	var znacznik = this.pobierzZnacznik(znacznik);
	
	if (znacznik == null || this.grupy[grupa] == undefined){
		return false;
	}
	
	this.grupy[grupa].addMarker(znacznik.pobierzZnacznik());
	this.grupyZnacznikow[znacznik.pobierzId()] = grupa;
	
	return true;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.usunZGrupy = function(znacznik){
	var znacznik = this.pobierzZnacznik(znacznik);
	var grupa = this.grupyZnacznikow[znacznik.pobierzId()];
	
	if (znacznik == null || grupa === undefined){
		return false;
	}
	
	var widocznyPrzed = znacznik.czyWidoczny();
	
	this.grupy[grupa].removeMarker(znacznik.pobierzZnacznik());
	delete this.grupyZnacznikow[znacznik.pobierzId()];
	
	znacznik.ustawWidocznosc(widocznyPrzed);
	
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
	var indeks = this.pobierzIndeksZnacznika(znacznik);
	if (indeks == null){
		return false;
	}
	
	this.usunZGrupy(this.znaczniki[indeks]);
	this.znaczniki[indeks].ustawWidocznosc(false);
	
	for(i = indeks; i < this.znaczniki.length - 1; i++){
		this.znaczniki[i] = this.znaczniki[i + 1];
	}
	
	return true;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.usunWszystkie = function(znacznik){
	for(i in this.znaczniki){
		var znacznik = this.znaczniki[i];
	
		this.usunZGrupy(znacznik);
		znacznik.ustawWidocznosc(false);
	}
	this.znaczniki = [];
	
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
/*
rodzaj - oba, marker, element
funkcja dostanie dwa parametry - znacznik i wysyłajacy menedzer znacznikow
*/
MenedzerZnacznikow.prototype.sluchajZdarzenia = function(zdarzenie, funkcja, rodzaj="oba"){
	(function(menedzerZnacznikow, funkcja){		
		funkcjaPriv = function(){
			var element = this;
			var znacznik = menedzerZnacznikow.pobierzZnacznik(element);
			funkcja(znacznik, menedzerZnacznikow);
		};
		
		menedzerZnacznikow.sluchajZdarzeniaPriv(zdarzenie, funkcja, rodzaj, funkcjaPriv);
	})(this, funkcja);
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.sluchajZdarzeniaPriv = function(zdarzenie, funkcja, rodzaj, funkcjaPriv){
	this.sluchacze[this.sluchacze.length] = {
		zdarzenie: zdarzenie,
		funkcja: funkcja,
		funkcjaPriv: funkcjaPriv,
		rodzaj: rodzaj,
	};
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.wycentrujWszystko = function(tylkoWybrane=false){
	var graniceMapy = new google.maps.LatLngBounds();
	
	for(i in this.znaczniki){
		if (!tylkoWybrane || this.znaczniki[i].czyWidoczny()){
			graniceMapy.extend(this.znaczniki[i].pobierzPozycje());
		}
	}
	
	this.mapa.fitBounds(graniceMapy);
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.wycentrujJeden = function(znacznik){
	var znacznik = this.pobierzZnacznik(znacznik);
	
	if (!this.mapa.getBounds().contains(znacznik.pobierzPozycje())){
		this.mapa.setCenter(znacznik.pobierzPozycje());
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





