
function Znacznik(id, pozycja, mapa, ikonaGlowna, ikonaZaznaczenie, powiazanyElement){
	// Przepisanie danych
	this.id = id;
	this.mapa = mapa;
	
	this.ikonaGlownaDane = ikonaGlowna;
	this.ikonaGlowna = stworzIkoneZnacznika(ikonaGlowna);
	
	this.ikonaZaznaczenieDane = ikonaZaznaczenie;
	this.ikonaZaznaczenie = stworzIkoneZnacznika(ikonaZaznaczenie);
	
	this.powiazanyElement = powiazanyElement;
	this.dane = {};
	
	// Inicjalizacja znacznika
	this.znacznik = new google.maps.Marker({
		position: pozycja,
		map: mapa,
		clickable: false,
	});
	this.znacznik.setIcon(this.ikonaGlowna);
	
	// Zdarzenia
	this.sluchacze = [];
	
	// Inicjalizacja danych
	this.widoczny = true;
	this.zaznaczony = false;
}

//------------------------------------------------------------------------------
Znacznik.prototype.ustawDane = function(dane){
	this.dane = dane;
}

//------------------------------------------------------------------------------
Znacznik.prototype.pobierzDane = function(){
	return this.dane;
}

//------------------------------------------------------------------------------
Znacznik.prototype.pobierzId = function(){
	return this.id;
}

//------------------------------------------------------------------------------
Znacznik.prototype.pobierzPozycje = function(){
	return obiektLatLng(this.znacznik.getPosition());
}

//------------------------------------------------------------------------------
Znacznik.prototype.ustawElement = function(element){
	this.powiazanyElement = element;
	
	for(i in this.sluchacze){
		var sluchacz = this.sluchacze[i];
		google.maps.event.clearListeners(this.znacznik, sluchacz.rodzaj);
	}
	
	for(i in this.sluchacze){
		var sluchacz = this.sluchacze[i];
		this.sluchajZdarzeniaPriv(sluchacz.zdarzenie, sluchacz.funkcja, sluchacz.rodzaj);
	}
}

//------------------------------------------------------------------------------
Znacznik.prototype.pobierzElement = function(){
	return this.powiazanyElement;
}

//------------------------------------------------------------------------------
Znacznik.prototype.pobierzZnacznik = function(){
	return this.znacznik;
}

//------------------------------------------------------------------------------
Znacznik.prototype.wysokoscZnacznika = function(){
	return this.ikonaGlownaDane.wysokosc;
}

//------------------------------------------------------------------------------
Znacznik.prototype.ustawZaznaczenie = function(zaznaczony){
	this.zaznaczony = zaznaczony;
	
	if (zaznaczony){
		this.znacznik.setIcon(this.ikonaZaznaczenie);
	}
	else {
		this.znacznik.setIcon(this.ikonaGlowna)
	}
}

//------------------------------------------------------------------------------
Znacznik.prototype.czyZaznaczony = function(){
	return this.zaznaczony;
}

//------------------------------------------------------------------------------
Znacznik.prototype.ustawWidocznosc = function(widoczny){
	if (widoczny){
		this.znacznik.setMap(this.mapa);
	}
	else {
		this.znacznik.setMap(null);
	}
	this.widoczny = widoczny;
	
	for(i in this.sluchacze){
		var sluchacz = this.sluchacze[i];
		if (sluchacz.zdarzenie == "togglevisibility"){
			sluchacz.funkcja(this);
		}
	}
}

//------------------------------------------------------------------------------
Znacznik.prototype.czyWidoczny = function(){
	return this.widoczny;
}

//------------------------------------------------------------------------------
/*
rodzaj - oba, marker, element
*/
Znacznik.prototype.sluchajZdarzenia = function(zdarzenie, funkcja, rodzaj){
	if (rodzaj === undefined){
		rodzaj = "oba";
	}

	this.sluchajZdarzeniaPriv(zdarzenie, funkcja, rodzaj);
	
	this.sluchacze[this.sluchacze.length] = {
		zdarzenie: zdarzenie,
		funkcja: funkcja,
		rodzaj: rodzaj,
	};
}

//------------------------------------------------------------------------------
Znacznik.prototype.sluchajZdarzeniaPriv = function(zdarzenie, funkcja, rodzaj){
	if (rodzaj === undefined){
		rodzaj = "oba";
	}

	var zdarzenieMarker = zdarzenie;
	var zdarzenieElement = zdarzenie;
	
	if (zdarzenieElement == "rightclick"){
		zdarzenieElement = "contextmenu"
	}
	if (zdarzenieElement == "mouseenter"){
		zdarzenieMarker = "mouseover"
	}
	if (zdarzenieElement == "togglevisibility"){ // Customowe zdarzenie
		return;
	}
	
	if (rodzaj == "oba" || rodzaj == "marker"){
		this.znacznik.setClickable(true);
		
		this.znacznik.addListener(zdarzenieMarker, funkcja);
	}
	
	if (rodzaj == "oba" || rodzaj == "element"){
		if (this.powiazanyElement != null && zdarzenieElement != null){
			$(this.powiazanyElement).on(zdarzenieElement, funkcja);
		}
	}
}
