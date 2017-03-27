//------------------------------------------------------------------------------
function GrupaZnacznikow(mapa, warstwaGrup){

        // czy to ta sama mapa, na którą wskaźnik przechowuje również warstwaGrup?
        // czemu tu jest osobny wskaźnik, skoro można go brac z warstwyGrup?
        this.mapa = mapa;
	
        this.warstwaGrup = warstwaGrup;
	this.znaczniki = []; 
        
        // przydział znaczników do podgrup, którymi mogą być:
        // - "wiadomosc"
        // - "zaladunek"
        // - "rozladunek"
        //  w tablicy kluczami są wszystkie znaczniki, a każdemu przypisana jest nazwa jego podgrupy
	this.podgrupy = {}; // Id znacznika -> podgrupa

        this.pozycja = {};
	
        // Co to? Ikona?
	var element = $(document.createElement("img"));
        
        // "element" warstwyGrup to jest obiekt DOM
        // "element" grupy znaczników to jest jej ikona
        // czemu mają taką samą nazwę? czy w jakiś sposób są swoimi odpowiednikami?
	warstwaGrup.pobierzElement().get(0).appendChild($(element).get(0));
	
	this.element = element;
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.dodaj = function(znacznik, podgrupa){	
	if (typeof(podgrupa) == 'undefined' || podgrupa === null){
		podgrupa = "1";
	}

	this.znaczniki[this.znaczniki.length] = znacznik
	this.podgrupy[znacznik.pobierzId()] = podgrupa;
	
	znacznik.pobierzZnacznik().setMap(null);
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.usun = function(znacznik){
	var indeks = this.znaczniki.indexOf(znacznik);
	
	if (indeks == -1){
		return false;
	}
	
	this.znaczniki.splice(indeks, 1);
	delete this.podgrupy[znacznik.pobierzId()];
	
	if (znacznik.czyWidoczny()){
		znacznik.pobierzZnacznik().setMap(this.mapa);
	}
	if (this.znaczniki.length == 0){
		this.ukryj(); // Usunięty zostanie przy odświeżaniu mapy
	}
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.usunWszystkie = function(){
	for(var i in this.znaczniki){
		var znacznik = this.znaczniki[i];
		if (znacznik.czyWidoczny()){
			znacznik.pobierzZnacznik().setMap(this.mapa);
		}
	}
	
	this.znaczniki = [];
	this.podgrupy = {};
	this.ukryj(); // Usunięty zostanie przy odświeżaniu mapy
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.iloscZnacznikow = function(){
	return this.znaczniki.length;
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.wszystkieZnaczniki = function(){
	return this.znaczniki;
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.ukryj = function(){
	this.element.remove();
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.pobierzElement = function(){
	return this.element;
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.zawiera = function(znacznik){
	return (this.podgrupy[znacznik.pobierzId()] != null);
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.odswiez = function() {	
    
        // obliczenie położenia x, y znacznika tej grupy 
        // (średnia z położeń znaczników w tej grupie)
	var lat = 0;
	var lng = 0;
	for(i in this.znaczniki){
		var znacznik = this.znaczniki[i];
		var latlng = obiektLatLng(znacznik.pobierzPozycje());
		lat += latlng.lat;
		lng += latlng.lng;
	}
	lat /= this.znaczniki.length;
	lng /= this.znaczniki.length;
	
	this.pozycja = {lat: lat, lng: lng};
	
        // narysowanie znacznika tej grupy na mapie
	if (this.warstwaGrup.gotowy){
		this.rysuj();
	}
}

//------------------------------------------------------------------------------
// Narysowanie znacznika grupy na mapie
GrupaZnacznikow.prototype.rysuj = function() {
	var overlayProjection = this.warstwaGrup.getProjection();

	var pozycjaZnacznika = overlayProjection.fromLatLngToDivPixel(new google.maps.LatLng(this.pozycja));
	
	var element = this.element;
	
	var daneIkony = this.opcjeZnacznika();
	
	var szerokosc = daneIkony.szerokosc;
	var wysokosc = daneIkony.wysokosc;
	
	element.attr("src", stworzIkoneZnacznika(daneIkony));
	element.css("position", "absolute");
	element.css("width", szerokosc + "px");
	element.css("height", wysokosc + "px");
	
	element.css("left", (pozycjaZnacznika.x - szerokosc/2) + "px");
	element.css("top", (pozycjaZnacznika.y - wysokosc) + "px");
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.pobierzPozycje = function() {
	return this.pozycja;
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.wysokoscZnacznika = function() {
	return this.opcjeZnacznika().wysokosc;
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.opcjeZnacznika = function() {
	for(i in this.warstwaGrup.opcjeGrup){
		var opcje = this.warstwaGrup.opcjeGrup[i];
		
		if (this.opcjePasuja(opcje)){
			if (this.zawieraZaznaczonyZnacznik(this.znaczniki)){
				return opcje.znacznik.zaznaczony;
			}
			return opcje.znacznik.domyslny;
		}
	}
	return null;
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.opcjePasuja = function(opcjeGrupy) {
	for(i in opcjeGrupy.podgrupy){
		var podgrupa = opcjeGrupy.podgrupy[i];
		if (!this.istniejeZnacznikPodgrupy(this.znaczniki, podgrupa)){
			return false;
		}
	}
	return true;
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.istniejeZnacznikPodgrupy = function(znaczniki, podgrupa) {
	for(i in znaczniki){
		var znacznik = znaczniki[i];
		if (this.podgrupy[znacznik.id] == podgrupa){
			return true;
		}
	}
	return false;
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.zawieraZaznaczonyZnacznik = function(znaczniki) {
	for(i in znaczniki){
		var znacznik = znaczniki[i];
		if (znacznik.czyZaznaczony()){
			return true;
		}
	}
	return false;
}
