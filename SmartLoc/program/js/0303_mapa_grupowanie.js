
WarstwaGrupZnacznikow.prototype = new google.maps.OverlayView();
	  
function WarstwaGrupZnacznikow(mapa, menedzerMarkerow, opcjeGrup){
	this.mapa = mapa;
	this.opcjeGrup = opcjeGrup;
	
	this.znaczniki = [];
	this.grupy = []; // Grupy
	this.podgrupy = {}; // Znacznik -> symbol podgrupy
	
	this.sluchacze = [];
	
	this.element = $(document.createElement("div"));
	this.element.css("position", "absolute");

	this.poprzedniZoom = 0;
	
	this.gotowy = false;
	this.setMap(mapa);
	
	(function(warstwaGrupZnacznikow){
		var zmianaZaznaczenia = function(){
			for(i in warstwaGrupZnacznikow.grupy){
				var grupa = warstwaGrupZnacznikow.grupy[i];
				grupa.odswiez();
			}
		};
		
		menedzerMarkerow.sluchajZdarzenia("selected", zmianaZaznaczenia);
		menedzerMarkerow.sluchajZdarzenia("deselected", zmianaZaznaczenia);
	})(this);
	
	(function(warstwaGrupZnacznikow, menedzerMarkerow){
		warstwaGrupZnacznikow.sluchajZdarzenia("click", function(grupa){
			menedzerMarkerow.zaznaczWybrane(grupa.wszystkieZnaczniki());
		});
	})(this, menedzerMarkerow);
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.onAdd = function() {
	var panes = this.getPanes();
	panes.floatPane.appendChild($(this.element).get(0));
	
	this.poprzedniZoom = this.mapa.getZoom();
	
	this.gotowy = true;
	
	(function(warstwaGrupZnacznikow){
		warstwaGrupZnacznikow.mapa.addListener("zoom_changed", function(){
			warstwaGrupZnacznikow.odswiez();
		});
	})(this);
};

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.draw = function() {
	this.odswiez();
};

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.onRemove = function() {
	this.element.remove();
	this.element = null;
};

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.odswiez = function() {
	if (this.poprzedniZoom < this.mapa.getZoom()){
		// Bliżej - rozbijamy grupę?
		
		for(var i = 0; i < this.grupy.length; i++){
			var grupa = this.grupy[i];
			var pozycjaGrupy = grupa.pozycja;
		
			for(var j = 0; j < grupa.wszystkieZnaczniki().length; j++){
				var znacznik = grupa.wszystkieZnaczniki()[j];
				var pozycjaZnacznika = znacznik.pobierzPozycje();
				
				if (this.odlegloscPx(pozycjaZnacznika, pozycjaGrupy) > promienGrupowaniaPx){ // Wyjmujemy znacznik z grupy
					grupa.usun(znacznik);
				}
			}
		}
	}
	
	// Zarówno po rozbiciu grup jak i po oddaleniu - łączymy znaczniki lub dodajemy je do grup?
	//do {
		var zmiana = false;
		
		for(var i = 0; i < this.znaczniki.length; i++){
			var znacznik1 = this.znaczniki[i];
			
			if (this.grupaZnacznika(znacznik1) != null){
				continue;
			}
			if (!znacznik1.czyWidoczny()){
				continue;
			}
			
			var pozycjaZnacznika1 = znacznik1.pobierzPozycje();
			
			var dodany = false;
			
			for(var j = 0; j < this.grupy.length; j++){
				var grupa = this.grupy[j];
				var pozycjaGrupy = grupa.pozycja;
				
				if (this.odlegloscPx(pozycjaZnacznika1, pozycjaGrupy) < promienGrupowaniaPx){ 
					grupa.dodaj(znacznik1, this.podgrupaZnacznika(znacznik1));
					dodany = true;
					zmiana = true;
					break;
				}
			}
				
			
			if (!dodany){ // Jak nie możemy dodać do grupy, to może uda się połączyć z innym znacznikiem w nową grupę?
				for(var j = i + 1; j < this.znaczniki.length; j++){
					var znacznik2 = this.znaczniki[j];
					
					if (this.grupaZnacznika(znacznik2) != null){
						continue;
					}
					if (!znacznik2.czyWidoczny()){
						continue;
					}
				
					var pozycjaZnacznika2 = znacznik2.pobierzPozycje();
					var odl = this.odlegloscPx(pozycjaZnacznika1, pozycjaZnacznika2);
					if (odl < promienGrupowaniaPx){ // Łączymy znaczniki w grupę
						this.nowaGrupa([znacznik1, znacznik2]);
						zmiana = true;
						break;
					}					
				}
			}
		}
		
		// A może łączymy grupy?
		
		for(var i = 0; i < this.grupy.length; i++){
			var grupa1 = this.grupy[i];
			var pozycjaGrupy1 = grupa1.pozycja;
			
			for(var j = i + 1; j < this.grupy.length; j++){
				var grupa2 = this.grupy[j];
				var pozycjaGrupy2 = grupa2.pozycja;
				
				if (grupa2 == undefined || grupa1 == grupa2){
					continue;
				}
									
				if (this.odlegloscPx(pozycjaGrupy1, pozycjaGrupy2) < promienGrupowaniaPx){ // Łączymy grupy
					var znaczniki = grupa2.wszystkieZnaczniki().slice(); // Slice robi kopię tablicy, inaczej mielibyśmy referencję
				
					grupa2.usunWszystkie(); // Potem zostanie usunięta całkowicie
	
					for(var k = 0; k < znaczniki.length; k++){
						var znacznik = znaczniki[k];
						grupa1.dodaj(znacznik, this.podgrupaZnacznika(znacznik));
						zmiana = true;
					}
				}
			}
		}
	//} while(zmiana);
	this.poprzedniZoom = this.mapa.getZoom();
	
	var kopiaGrup = this.grupy.slice();
	for(i in kopiaGrup){
		var grupa = kopiaGrup[i];
		
		if (grupa.iloscZnacznikow() <= 1){
			grupa.usunWszystkie();
			
			var indeks = this.grupy.indexOf(grupa);
			this.grupy.splice(indeks, 1);
			
			grupa.ukryj();
		}
	}
	
	for(i in this.grupy){
		var grupa = this.grupy[i];
		grupa.odswiez();
	}
};

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.nowaGrupa = function(znaczniki){
	var grupa = new GrupaZnacznikow(this.mapa, this);
	
	this.grupy[this.grupy.length] = grupa;

	for(var i in znaczniki){
		var znacznik = znaczniki[i];
		grupa.dodaj(znacznik, this.podgrupaZnacznika(znacznik));
	}
	
	this.sluchajWszystkieZdarzenia(grupa);
	
	grupa.odswiez();
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.grupaZnacznika = function(znacznik) {
	for(var i in this.grupy){
		var grupa = this.grupy[i];
		if (grupa.zawiera(znacznik)){
			return grupa;
		}
	}
	return null;
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.podgrupaZnacznika = function(znacznik) {
	return this.podgrupy[znacznik.pobierzId()];
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.dodajZnacznik = function(znacznik, podgrupa) {
	this.znaczniki[this.znaczniki.length] = znacznik;
	this.podgrupy[znacznik.id] = podgrupa;
	
	var overlayProjection = this.getProjection();
	
	var pozycjaZnacznika = znacznik.pobierzPozycje();
	
	var wybranaGrupa;
	for(i in this.grupy){
		var grupa = this.grupy[i];
		var pozycjaGrupy = grupa.pozycja;
		
		if (this.odlegloscPx(pozycjaZnacznika, pozycjaGrupy) < promienGrupowaniaPx){
			wybranaGrupa = grupa;
			break;
		}
	}
	if (wybranaGrupa === undefined){
		for(var i in this.znaczniki){
			var znacznik2 = this.znaczniki[i];
			
			if (znacznik == znacznik2){
				continue;
			}
			if (this.grupaZnacznika(znacznik2) != null){
				continue;
			}
			
			var pozycjaZnacznika2 = znacznik2.pobierzPozycje();
			
			if (this.odlegloscPx(pozycjaZnacznika, pozycjaZnacznika2) < promienGrupowaniaPx){
				wybranaGrupa = this.nowaGrupa([znacznik, znacznik2]);
				break;
			}
		}
	}
	
	if (wybranaGrupa !== undefined){
		grupa.dodaj(znacznik, podgrupa);
		wybranaGrupa.odswiez();
	}
	
	
	(function(warstwaGrupZnacznikow){
		znacznik.sluchajZdarzenia("togglevisibility", function(znacznik){
			if (znacznik.czyWidoczny()){
				warstwaGrupZnacznikow.odswiez();
			}
			else {
				var grupa = warstwaGrupZnacznikow.grupaZnacznika(znacznik);
				if (grupa != null){
					grupa.usun(znacznik);
				}
			}
		});
	})(this);
};

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.odlegloscM = function(latlng1, latlng2) {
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
WarstwaGrupZnacznikow.prototype.odlegloscPx = function(latlng1, latlng2) {
	latlng1 = obiektLatLng(latlng1);
	latlng2 = obiektLatLng(latlng2);
	
	var res = this.odlegloscM(latlng1, latlng2) / metryNaPixel(latlng1.lat, this.mapa.getZoom());
	//console.log(res);
	return res;
};

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.usunZnacznik = function(znacznik) {	
	var indeks = this.znaczniki.indexOf(znacznik);
	if (indeks == -1){
		return false;
	}
	
	this.znaczniki.splice(indeks, 1);
	
	var grupa = this.grupaZnacznika(znacznik);
	if (grupa == null){
		return true;
	}
	grupa.usun(znacznik);
	grupa.odswiez();
	
	return true;
};

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.pobierzElement = function() {
	return $(this.element);
};


//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.sluchajZdarzenia = function(zdarzenie, funkcja){
	for(var i in this.grupy){
		this.sluchajZdarzeniaPriv(this.grupy[i], zdarzenie, funkcja);
	}
	
	this.sluchacze[this.sluchacze.length] = {
		zdarzenie: zdarzenie,
		funkcja: funkcja,
	};
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.sluchajWszystkieZdarzenia = function(grupa){
	for(var i in this.sluchacze){
		var sluchacz = this.sluchacze[i];
		
		this.sluchajZdarzeniaPriv(grupa, sluchacz.zdarzenie, sluchacz.funkcja);
	}
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.sluchajZdarzeniaPriv = function(grupa, zdarzenie, funkcja){
	var element = grupa.element;
	
	(function(grupa, funkcja){
		element.on(zdarzenie, function(){
			funkcja(grupa);
		});
	})(grupa, funkcja);
}


//==============================================================================
function GrupaZnacznikow(mapa, warstwaGrup){
	this.mapa = mapa;
	this.warstwaGrup = warstwaGrup;
	this.znaczniki = []; 
	this.podgrupy = {}; // Id znacznika -> podgrupa
	this.pozycja = {};
	
	var element = $(document.createElement("img"));
	warstwaGrup.pobierzElement().get(0).appendChild($(element).get(0));
	
	this.element = element;
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.dodaj = function(znacznik, podgrupa="1"){	
	this.znaczniki[this.znaczniki.length] = znacznik
	this.podgrupy[znacznik.pobierzId()] = podgrupa;
	
	znacznik.pobierzZnacznik().setMap(null);
}

//------------------------------------------------------------------------------
GrupaZnacznikow.prototype.usun = function(znacznik){
	var indeks = this.znaczniki.indexOf(znacznik);
	this.znaczniki.splice(indeks, 1);
	delete this.podgrupy[znacznik.pobierzId()];
	
	if (znacznik.czyWidoczny()){
		znacznik.pobierzZnacznik().setMap(this.mapa);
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
	
	if (this.warstwaGrup.gotowy){
		this.rysuj();
	}
}

//------------------------------------------------------------------------------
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