
WarstwaGrupZnacznikow.prototype = new google.maps.OverlayView();
	  
function WarstwaGrupZnacznikow(mapa, menedzerMarkerow, opcjeGrup){
	this.mapa = mapa;
	this.opcjeGrup = opcjeGrup;
	
	this.znaczniki = [];
	this.grupy = [];
	this.podgrupy = {};
	this.grupyZnacznikow = {};
	
	this.sluchacze = [];
	
	this.element = $(document.createElement("div"));
	this.element.css("position", "absolute");

	this.poprzedniZoom = 0;
	
	this.gotowy = false;
	this.setMap(mapa);
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.onAdd = function() {
	var panes = this.getPanes();
	panes.floatPane.appendChild($(this.element).get(0));
	
	this.poprzedniZoom = this.mapa.getZoom();
	
	this.gotowy = true;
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
	if (this.poprzedniZoom != this.mapa.getZoom()){
		if (this.poprzedniZoom < this.mapa.getZoom()){
			// Bliżej - rozbijamy grupę?
			
			for(var i = 0; i < this.grupy.length; i++){
				var grupa = this.grupy[i];
				var pozycjaGrupy = grupa.pozycja;
			
				for(var j = 0; j < grupa.znaczniki.length; j++){
					var znacznik = grupa.znaczniki[j];
					var pozycjaZnacznika = znacznik.pobierzPozycje();
					
					if (this.odlegloscPx(pozycjaZnacznika, pozycjaGrupy) > promienGrupowaniaPx){ // Wyjmujemy znacznik z grupy
						this.usunZnacznikZGrupy(znacznik, grupa);
					}
				}
			}
		}
		
		// Zarówno po rozbiciu grup jak i po oddaleniu - łączymy znaczniki lub dodajemy je do grup?
		do {
			var zmiana = false;
			
			for(var i = 0; i < this.znaczniki.length; i++){
				var znacznik1 = this.znaczniki[i];
				
				if (this.grupaZnacznika(znacznik1) != null){
					continue;
				}
				
				var pozycjaZnacznika1 = znacznik1.pobierzPozycje();
				
				var dodany = false;
				
				for(var j = 0; j < this.grupy.length; j++){
					var grupa = this.grupy[j];
					var pozycjaGrupy = grupa.pozycja;
					
					if (this.odlegloscPx(pozycjaZnacznika1, pozycjaGrupy) < promienGrupowaniaPx){ 
						this.dodajZnacznikDoGrupy(znacznik1, grupa);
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
						var znaczniki = grupa2.znaczniki.slice(); // Slice robi kopię tablicy, inaczej mielibyśmy referencję
					
						this.usunGrupe(grupa2);
		
						for(var k = 0; k < znaczniki.length; k++){
							var znacznik = znaczniki[k];
							this.dodajZnacznikDoGrupy(znacznik, grupa1);
							zmiana = true;
						}
					}
				}
			}
		} while(zmiana);
		this.poprzedniZoom = this.mapa.getZoom();
	}
	
	for(i in this.grupy){
		var grupa = this.grupy[i];
		this.odswiezGrupe(grupa);
	}
};

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.nowaGrupa = function(znaczniki){
	var element = $(document.createElement("img"));
	$(this.element).get(0).appendChild($(element).get(0));
		
	var grupa = {
		znaczniki: [],
		element: element
	};
	
	this.grupy[this.grupy.length] = grupa;

	for(var i in znaczniki){
		this.dodajZnacznikDoGrupy(znaczniki[i], grupa);
	}
	
	this.sluchajWszystkieZdarzenia(grupa);
	
	this.odswiezGrupe(grupa);
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.usunGrupe = function(grupa){
	if (grupa.znaczniki.length > 0){ // Grupa sama się usunie przy usuwaniu ostatniego znacznika
		for(var i in grupa.znaczniki){
			var znacznik = grupa.znaczniki[i];
			this.usunZnacznikZGrupy(znacznik, grupa);
		}
	}
	else {
		// Nie ma co usuwać, usuwamy ręcznie od razu
		grupa.element.remove();
		
		var indeks = this.grupy.indexOf(grupa);
		this.grupy.splice(indeks, 1);
	}
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.odswiezGrupe = function(grupa) {
	if (grupa.znaczniki.length == 1){
		this.usunGrupe(grupa);
		
		return;
	}
	if (grupa.znaczniki.length == 0){
		this.usunGrupe(grupa);
	
		return;
	}
	
	var lat = 0;
	var lng = 0;
	for(i in grupa.znaczniki){
		var znacznik = grupa.znaczniki[i];
		var latlng = obiektLatLng(znacznik.pobierzPozycje());
		lat += latlng.lat;
		lng += latlng.lng;
	}
	lat /= grupa.znaczniki.length;
	lng /= grupa.znaczniki.length;
	
	grupa.pozycja = {lat: lat, lng: lng};
	
	if (this.gotowy){
		this.rysujGrupe(grupa);
	}
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.rysujGrupe = function(grupa) {
	var overlayProjection = this.getProjection();

	var pozycjaZnacznika = overlayProjection.fromLatLngToDivPixel(new google.maps.LatLng(grupa.pozycja));
	
	var element = grupa.element;
	
	var daneIkony = this.opcjeZnacznikaGrupy(grupa);
	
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
WarstwaGrupZnacznikow.prototype.opcjeZnacznikaGrupy = function(grupa) {
	for(i in this.opcjeGrup){
		var opcje = this.opcjeGrup[i];
		
		if (this.opcjeGrupyPasuja(grupa, opcje)){
			if (this.zawieraZaznaczonyZnacznik(grupa.znaczniki)){
				return opcje.znacznik.zaznaczony;
			}
			return opcje.znacznik.domyslny;
		}
	}
	
	return null;
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.opcjeGrupyPasuja = function(grupa, opcjeGrupy) {
	for(i in opcjeGrupy.podgrupy){
		var podgrupa = opcjeGrupy.podgrupy[i];
		if (!istniejeZnacznikPodgrupy(grupa.znaczniki, podgrupa)){
			return false;
		}
	}
	return true;
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.istniejeZnacznikPodgrupy = function(znaczniki, podgrupa) {
	for(i in znaczniki){
		var znacznik = znaczniki[i];
		if (this.podgrupy[znacznik.id] == podgrupa){
			return true;
		}
	}
	return false;
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.zawieraZaznaczonyZnacznik = function(znaczniki) {
	for(i in znaczniki){
		var znacznik = znaczniki[i];
		if (znacznik.czyZaznaczony()){
			return true;
		}
	}
	return false;
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.grupaZnacznika = function(znacznik) {
	return this.grupyZnacznikow[znacznik.id];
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
		this.dodajZnacznikDoGrupy(znacznik, wybranaGrupa, podgrupa);
		this.odswiezGrupe(wybranaGrupa);
	}
};

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.dodajZnacznikDoGrupy = function(znacznik, grupa) {
	if (this.grupyZnacznikow[znacznik.id] != undefined){
		console.log(this.grupyZnacznikow[znacznik.id]);
	}
	
	grupa.znaczniki[grupa.znaczniki.length] = znacznik;
	znacznik.pobierzZnacznik().setMap(null);
	this.grupyZnacznikow[znacznik.id] = grupa;
}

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
	
	var grupa = this.grupyZnacznikow[znacznik.id];
	if (grupa == null){
		return true;
	}
	this.usunZnacznikZGrupy(znacznik, grupa);
	this.odswiezGrupe(grupa);
	
	return true;
};

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.usunZnacznikZGrupy = function(znacznik, grupa) {	
	var indeks = grupa.znaczniki.indexOf(znacznik);
	grupa.znaczniki.splice(indeks, 1);
	znacznik.pobierzZnacznik().setMap(this.mapa);
	
	delete this.grupyZnacznikow[znacznik.id];	
	
	if (grupa.znaczniki.length == 1){
		this.usunZnacznikZGrupy(grupa.znaczniki[0], grupa);
		return;
	}
	
	if (grupa.znaczniki.length == 0){
		grupa.element.remove();
		
		var indeks = this.grupy.indexOf(grupa);
		this.grupy.splice(indeks, 1);
	}
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.pobierzElement = function() {
	return this.element;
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
	
	(function(znaczniki, funkcja){
		element.on(zdarzenie, function(){
			funkcja(znaczniki);
		});
	})(grupa.znaczniki, funkcja);
}