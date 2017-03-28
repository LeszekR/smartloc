
WarstwaGrupZnacznikow.prototype = new google.maps.OverlayView();
	  
//------------------------------------------------------------------------------
function WarstwaGrupZnacznikow(mapa, menedzerMarkerow, opcjeGrup){
	this.mapa = mapa;
        
        // => Co to?
	this.opcjeGrup = opcjeGrup;
	
        // Czy to są znaczniki nie należące do żadnych grup?
        // Jesli tak, to dlaczego przechowywane są w obiekcie, który nazywa się warstwa grup skoro nie należą do grup?
        // Jeśli tak to chyba powinna nazywać się WarstwaZnaczników? A w niej znaczniki solo i grup.
	this.znaczniki = [];
        this.podgrupy = {}; // Znacznik -> symbol podgrupy

        // Grupy 
        // => Co to? - znaczniki zagregowane, gdy leżą zbyt blisko siebie na ekranie?
        this.grupy = [];    
	
	this.sluchacze = [];
	
        // element = element DOM strony
	this.element = $(document.createElement("div"));
	this.element.css("position", "absolute");

	this.poprzedniZoom = 0;
	this.gotowy = false;
        
        // Dziedziczy po API Google
	this.setMap(mapa);
	
//	(function(warstwaGrupZnacznikow){
//		var zmianaZaznaczenia = function(){
//			for(i in warstwaGrupZnacznikow.grupy){
//				var grupa = warstwaGrupZnacznikow.grupy[i];
//				grupa.odswiez();
//			}
//		};
//		
//		menedzerMarkerow.sluchajZdarzenia("selected", zmianaZaznaczenia);
//		menedzerMarkerow.sluchajZdarzenia("deselected", zmianaZaznaczenia);
//	})(this);
        var warstwa = this;
        var zmianaZaznaczenia = function(){
            for(i in warstwa.grupy)
                warstwa.grupy[i].odswiez();
        };
        menedzerMarkerow.sluchajZdarzenia("selected", zmianaZaznaczenia);
        menedzerMarkerow.sluchajZdarzenia("deselected", zmianaZaznaczenia);
}

//------------------------------------------------------------------------------
WarstwaGrupZnacznikow.prototype.onAdd = function() {
	var panes = this.getPanes();
	panes.floatPane.appendChild($(this.element).get(0));
	
	this.poprzedniZoom = this.mapa.getZoom();
	
	this.gotowy = true;
	
//	(function(warstwaGrupZnacznikow){
//		warstwaGrupZnacznikow.mapa.addListener("zoom_changed", function(){
//			warstwaGrupZnacznikow.odswiez();
//		});
//	})(this);
        var un = this;
        this.mapa.addListener("zoom_changed", function(){
                un.odswiez();
        });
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
	// Bliżej - rozbijamy grupę?
	
	for(var i = 0; i < this.grupy.length; i++){
		var grupa = this.grupy[i];
		var pozycjaGrupy = grupa.pozycja;
	
		for(var j = 0; j < grupa.wszystkieZnaczniki().length; j++){
			var znacznik = grupa.wszystkieZnaczniki()[j];
			var pozycjaZnacznika = znacznik.pobierzPozycje();
			
			if (!znacznik.czyWidoczny()){
				grupa.usun(znacznik);
				continue;
			}
			
			if (this.odlegloscPx(pozycjaZnacznika, pozycjaGrupy) > promienGrupowaniaPx){ // Wyjmujemy znacznik z grupy
				grupa.usun(znacznik);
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
WarstwaGrupZnacznikow.prototype.odlegloscPx = function(latlng1, latlng2) {
	latlng1 = obiektLatLng(latlng1);
	latlng2 = obiektLatLng(latlng2);
	
	var res = odlegloscM(latlng1, latlng2) / metryNaPixel(latlng1.lat, this.mapa.getZoom());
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

