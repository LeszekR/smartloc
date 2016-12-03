
function MenedzerZnacznikow(mapa){
	// Przepisanie danych
	this.mapa = mapa;
	
	// Inicjalizacja danych
	this.znaczniki = [];
	this.grupy = {};
	this.grupyZnacznikow = {};
	
	this.licznikPokazaniaDanych = null
	
	// {zdarzenie: "", rodzaj: "znacznik|element|oba", funkcja: "", funkcjaPriv: "", rodzajObiektu="znacznik|grupa"}
	// funkcjaPriv ma za zadanie wywołać funkcję
	this.sluchacze = [];

	this.sluchajZdarzenia("click", function(znacznik, menedzerZnacznikow){
		menedzerZnacznikow.zaznaczWybrane([znacznik]);
	}, "oba");
	
	this.informacje = new WarstwaInformacji(this.mapa, this);
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.dodaj = function(znacznik){
	this.znaczniki[this.znaczniki.length] = znacznik;
	
	for(var i in this.sluchacze){
		var sluchacz = this.sluchacze[i];
		
		if (sluchacz.rodzajObiektu != "znacznik"){
			continue;
		}
		if (sluchacz.zdarzenie == "selected" || sluchacz.zdarzenie == "deselected"){ // Customowe zdarzenie
			continue;
		}
		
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
MenedzerZnacznikow.prototype.dodajDoGrupy = function(znacznik, grupa, podgrupa="1"){
	var znacznik = this.pobierzZnacznik(znacznik);
	
	if (znacznik == null || this.grupy[grupa] == undefined){
		return false;
	}
	
	this.grupy[grupa].dodajZnacznik(znacznik, podgrupa);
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
	
	this.grupy[grupa].usunZnacznik(znacznik);
	delete this.grupyZnacznikow[znacznik.pobierzId()];
	
	znacznik.ustawWidocznosc(widocznyPrzed);
	
	return true;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.utworzGrupe = function(id, opcjeZnacznikow){	
	var grupa = new WarstwaGrupZnacznikow(this.mapa, this, opcjeZnacznikow);
	
	for(var i in this.sluchacze){
		var sluchacz = this.sluchacze[i];
		
		if (sluchacz.rodzajObiektu != "grupa"){
			continue;
		}
		
		var zdarzenie = sluchacz.zdarzenie;
		var funkcja = sluchacz.funkcja;
		
		grupa.sluchajZdarzenia(zdarzenie, funkcja);
	}
	
	this.grupy[id] = grupa;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.odswiezGrupy = function(){	
	for(var i in this.grupy){
		this.grupy[i].odswiez();
	}
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.usun = function(znacznik){
	var indeks = this.pobierzIndeksZnacznika(znacznik);
	if (indeks == null){
		return false;
	}
	
	this.usunZGrupy(this.znaczniki[indeks]);
	this.znaczniki[indeks].ustawWidocznosc(false);
	
	this.znaczniki.splice(indeks, 1);
	
	return true;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.usunWszystkie = function(znacznik){
	for(var i in this.znaczniki){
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
	for(var i in this.znaczniki){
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
	
	for(var i in wybrane){
		indeksy[indeksy.length] = this.pobierzIndeksZnacznika(wybrane[i]);
	}

	for(var i in this.znaczniki){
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
	for(var i in this.znaczniki){
		var znacznik = this.znaczniki[i];
		if (znacznik.czyZaznaczony()){
			znacznik.ustawZaznaczenie(false);
			this.powiadomOdznaczenie(znacznik);
		}
	}
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.powiadomZaznaczenie = function(znacznik){
	for(var i in this.sluchacze){
		var sluchacz = this.sluchacze[i];
		
		if (sluchacz.rodzajObiektu != "znacznik"){
			continue;
		}
		if (sluchacz.zdarzenie != "selected"){
			continue;
		}
		
		sluchacz.funkcja(znacznik);
	}
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.powiadomOdznaczenie = function(znacznik){
	for(var i in this.sluchacze){
		var sluchacz = this.sluchacze[i];
		
		if (sluchacz.rodzajObiektu != "znacznik"){
			continue;
		}
		if (sluchacz.zdarzenie != "deselected"){
			continue;
		}
		
		sluchacz.funkcja(znacznik);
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
		
		menedzerZnacznikow.sluchajZdarzeniaPriv(zdarzenie, funkcja, rodzaj, funkcjaPriv, "znacznik");
	})(this, funkcja);
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.sluchajZdarzeniaGrup = function(zdarzenie, funkcja){
	this.sluchajZdarzeniaPriv(zdarzenie, funkcja, "", funkcja, "grupa");
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.sluchajZdarzeniaPriv = function(zdarzenie, funkcja, rodzaj, funkcjaPriv, rodzajObiektu){
	this.sluchacze[this.sluchacze.length] = {
		zdarzenie: zdarzenie,
		funkcja: funkcja,
		funkcjaPriv: funkcjaPriv,
		rodzaj: rodzaj,
		rodzajObiektu: rodzajObiektu,
	};
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.wycentrujWszystko = function(tylkoWybrane=false){
	var graniceMapy = new google.maps.LatLngBounds();
	
	for(var i in this.znaczniki){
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
	
	for(var i in this.znaczniki){
		var znacznik = this.znaczniki[i];
		if (znacznik.czyZaznaczony()){
			wynik[wynik.length] = znacznik;
		}
	}
	
	return wynik;
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.pokazInformacje = function(element, dane, opoznienie){
	clearTimeout(this.licznikPokazaniaDanych);
	
	var informacje = this.informacje;
	
	this.licznikPokazaniaDanych = setTimeout(function(){
		informacje.pokaz(element, dane);
	}, opoznienie);
}

MenedzerZnacznikow.prototype.ukryjInformacje = function(){
	clearTimeout(this.licznikPokazaniaDanych);
	this.informacje.ukryj();
}




