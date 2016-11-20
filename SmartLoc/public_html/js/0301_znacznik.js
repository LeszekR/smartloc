
function Znacznik(id, pozycja, mapa, ikonaGlowna, ikonaZaznaczenie, powiazanyElement = null){
	// Przepisanie danych
	this.id = id;
	this.mapa = mapa;
	this.ikonaGlowna = this.stworzIkone(ikonaGlowna);
	this.ikonaZaznaczenie = this.stworzIkone(ikonaZaznaczenie);
	this.powiazanyElement = powiazanyElement;
	this.dane = {};
	
	// Inicjalizacja znacznika
	this.znacznik = new google.maps.Marker({
		position: pozycja,
		map: mapaSamochodow,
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
Znacznik.prototype.stworzIkone = function(dane){
	if (dane instanceof Object){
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
	
	// Link
	return dane;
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
	return this.znacznik.getPosition();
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
}

//------------------------------------------------------------------------------
Znacznik.prototype.czyWidoczny = function(){
	return this.widoczny;
}

//------------------------------------------------------------------------------
/*
rodzaj - oba, marker, element
*/
Znacznik.prototype.sluchajZdarzenia = function(zdarzenie, funkcja, rodzaj="oba"){
	this.sluchajZdarzeniaPriv(zdarzenie, funkcja, rodzaj);
	
	this.sluchacze[this.sluchacze.length] = {
		zdarzenie: zdarzenie,
		funkcja: funkcja,
		rodzaj: rodzaj,
	};
}

//------------------------------------------------------------------------------
Znacznik.prototype.sluchajZdarzeniaPriv = function(zdarzenie, funkcja, rodzaj="oba"){
	var zdarzenieMarker = zdarzenie;
	var zdarzenieElement = zdarzenie;
	
	if (zdarzenieElement == "rightclick"){
		zdarzenieElement = "contextmenu"
	}
	
	if (rodzaj == "oba" || rodzaj == "marker"){
		this.znacznik.setClickable(true);
		
		this.znacznik.addListener(zdarzenie, funkcja);
	}
	
	if (rodzaj == "oba" || rodzaj == "element"){
		if (this.powiazanyElement != null){
			$(this.powiazanyElement).on(zdarzenie, funkcja);
		}
	}
}