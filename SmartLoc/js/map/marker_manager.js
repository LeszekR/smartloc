
function MenedzerZnacznikow(mapa, opcje){
	if(typeof(opcje) == 'undefined' || opcje === null){
		opcje = {};
	}
	// Przepisanie danych
	this.mapa = mapa;
	
	// Inicjalizacja danych
	this.znaczniki = [];
	this.grupy = {};
	this.grupyZnacznikow = {};
	
	this.licznikPokazaniaDanych = null;
	
	// {zdarzenie: "", rodzaj: "znacznik|element|oba", funkcja: "", funkcjaPriv: "", rodzajObiektu="znacznik|grupa"}
	// funkcjaPriv ma za zadanie wywołać funkcję
	this.sluchacze = [];
	
	this.informacje = new WarstwaInformacji(this.mapa, this);
	
	this.ctrl = false; // Google mapy nie przekazują tych danych w eventach
	this.shift = false;
	
	if (opcje.zaawansowaneZaznaczanie === true){
		// Zaznaczanie z ctrl i shift
		// Shift działa dzięki sprawdzaniu kolejności powiązanych elementów
		(function(menedzerZnacznikow){
			$(window).keydown(function(e){
				if(e.which == 16){
					menedzerZnacznikow.shift = true;
				}
				if(e.which == 17){
					menedzerZnacznikow.ctrl = true;
				}
			});
			$(window).keyup(function(e){
				if(e.which == 16){
					menedzerZnacznikow.shift = false;
				}
				if(e.which == 17){
					menedzerZnacznikow.ctrl = false;
				}
			});
		})(this);
	}
	
	(function(menedzerZnacznikow){
		menedzerZnacznikow.sluchajZdarzenia("click", function(znacznik, menedzerZnacznikow){
			menedzerZnacznikow.zaznaczenieZdarzenie(znacznik);
		});
		menedzerZnacznikow.sluchajZdarzeniaGrup("click", function(grupa){
			menedzerZnacznikow.zaznaczenieZdarzenie(grupa);
		});
	})(this);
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
MenedzerZnacznikow.prototype.dodajDoGrupy = function(znacznik, grupa, podgrupa){
	if (typeof(podgrupa) == 'undefined' || podgrupa === null){
		podgrupa = "1";
	}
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
MenedzerZnacznikow.prototype.usun = function(znacznik){
	var indeks = this.pobierzIndeksZnacznika(znacznik);
	if (indeks == null){
		return false;
	}
	
	if (grupaZnacznika(this.znaczniki[indeks]) != null){
		this.usunZGrupy(this.znaczniki[indeks]);
		this.odswiezGrupy();	
	}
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
	this.odswiezGrupy();
	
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
// Element - znacznik albo grupa
MenedzerZnacznikow.prototype.zaznaczenieZdarzenie = function(element){
	var znaczniki;
	if (element.__proto__.constructor == Znacznik){ // Znacznik
		znaczniki = [element]
	}
	else { // Grupa
		znaczniki = element.wszystkieZnaczniki();
	}
	
	var wybrane = [];
	
	if (this.ctrl){
		wybrane = this.pobierzZaznaczone();
	}
	if (this.shift){
		document.getSelection().removeAllRanges();
		
		if (znaczniki.length == 1){
			var zaznaczone = this.pobierzZaznaczone();
			
			var poczatek = $(zaznaczone[zaznaczone.length - 1].pobierzElement()).index();
			var koniec = $(znaczniki[0].pobierzElement()).index();
			
			if (koniec < poczatek){
				var tmp = poczatek;
				poczatek = koniec;
				koniec = tmp;
			}
			
			if (!this.ctrl){
				wybrane = [zaznaczone[zaznaczone.length - 1]];
			}
			
			for(i in this.znaczniki){
				var znacznik = this.znaczniki[i];
				var pozycja = $(znacznik.pobierzElement()).index();
				
				if (poczatek < pozycja && pozycja <= koniec){
					if (wybrane.indexOf(znacznik) < 0){
						wybrane[wybrane.length] = znacznik;
					}
				}
			}
		}
	}
	else {
		var zaznacz = false;
		for(var i in znaczniki){
			var znacznik = znaczniki[i];
				
			if (!znacznik.czyZaznaczony()){
				zaznacz = true;
			}
		}
		
		if (zaznacz){
			for(var i in znaczniki){
				var znacznik = znaczniki[i];
				
				if (wybrane.indexOf(znacznik) < 0){
					wybrane[wybrane.length] = znacznik;
				}
			}
		}
		else { // usuń zaznaczenie
			for(var i in znaczniki){
				var znacznik = znaczniki[i];
				
				var indeks = wybrane.indexOf(znacznik)
				
				if (indeks >= 0){
					wybrane.splice(indeks, 1);
				}
			}
		}
	}
	
	this.zaznaczWybrane(wybrane);
	this.wycentrujWszystko(true);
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
MenedzerZnacznikow.prototype.sluchajZdarzenia = function(zdarzenie, funkcja){
	if (typeof(rodzaj) == 'undefined' || rodzaj === null){
		rodzaj = "oba";
	}

	(function(menedzerZnacznikow, funkcja){		
		funkcjaPriv = function(e){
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
MenedzerZnacznikow.prototype.wycentrujWszystko = function(tylkoWybrane){
	if (typeof(tylkoWybrane) == 'undefined' || tylkoWybrane === null){
		tylkoWybrane = false;
	}

	var graniceMapy = new google.maps.LatLngBounds();
	var poprzednieGranice = this.mapa.getBounds();
	var centruj = false;
	if (poprzednieGranice === undefined){
		centruj = true;
	}
	
	for(var i in this.znaczniki){
		var znacznik = this.znaczniki[i];
		
		if (!tylkoWybrane || znacznik.czyZaznaczony()){
			graniceMapy.extend(znacznik.pobierzPozycje());
			
			if (!centruj && !poprzednieGranice.contains(znacznik.pobierzPozycje())){
				centruj = true;
			}
		}
	}
	
	if (centruj){
		this.mapa.fitBounds(graniceMapy);
		if (this.mapa.getZoom() > 15){
			this.mapa.setZoom(15);
		}
	}
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.wycentrujJeden = function(znacznik){
	var znacznik = this.pobierzZnacznik(znacznik);
	
	if (this.mapa.getBounds() !== undefined && !this.mapa.getBounds().contains(znacznik.pobierzPozycje())){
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
MenedzerZnacznikow.prototype.pokazWszystkie = function(){
	for(var i in this.znaczniki){
		var znacznik = this.znaczniki[i];
		if (!znacznik.czyWidoczny()){
			znacznik.ustawWidocznosc(true);
		}
	}
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.pokazZaznaczone = function(){
	for(var i in this.znaczniki){
		var znacznik = this.znaczniki[i];
		
		var widoczny = znacznik.czyWidoczny();
		var zaznaczony = znacznik.czyZaznaczony();
		
		if (widoczny != zaznaczony){
			znacznik.ustawWidocznosc(zaznaczony);
		}
	}
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.pokazInformacje = function(element, dane, opoznienie){
	clearTimeout(this.licznikPokazaniaDanych);
	
	var informacje = this.informacje;
	
	this.licznikPokazaniaDanych = setTimeout(function(){
		informacje.pokaz(element, dane);
	}, opoznienie);
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.ukryjInformacje = function(){
	clearTimeout(this.licznikPokazaniaDanych);
	this.informacje.ukryj();
}

//------------------------------------------------------------------------------
MenedzerZnacznikow.prototype.odswiezGrupy = function(){
	for(var i in this.grupy){
		this.grupy[i].odswiez();
	}
}



