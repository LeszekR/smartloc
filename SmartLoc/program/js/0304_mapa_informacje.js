
WarstwaInformacji.prototype = new google.maps.OverlayView();
	  
function WarstwaInformacji(mapa, menedzerMarkerow){
	this.mapa = mapa;
	
	this.pozycja = "";
	this.dane = "";
	this.wysokoscZnacznika = 0;
	
	this.element = $(document.createElement("div"));
	this.element.css("position", "absolute");
	this.element.addClass("dymekInformacji");
	this.element.addClass("ukryj");
	
	this.setMap(mapa);
}

//------------------------------------------------------------------------------
WarstwaInformacji.prototype.onAdd = function() {
	var panes = this.getPanes();
	panes.floatPane.appendChild($(this.element).get(0));
	
	this.poprzedniZoom = this.mapa.getZoom();
		
	(function(warstwaInformacji){
		warstwaInformacji.mapa.addListener("zoom_changed", function(){
			warstwaInformacji.ukryj();
		});
	})(this);
};

//------------------------------------------------------------------------------
WarstwaInformacji.prototype.draw = function() {
	if (this.pozycja != null){
		this.odswiez(this.pozycja, this.dane, this.wysokoscZnacznika);
	}
};

//------------------------------------------------------------------------------
WarstwaInformacji.prototype.onRemove = function() {
	this.element.remove();
	this.element = null;
};

//------------------------------------------------------------------------------
WarstwaInformacji.prototype.pokaz = function(element, dane) {
	this.odswiez(element.pobierzPozycje(), dane, element.wysokoscZnacznika());
};

//------------------------------------------------------------------------------
WarstwaInformacji.prototype.odswiez = function(pozycja, dane, wysokoscZnacznika) {
	this.pozycja = pozycja;
	this.dane = dane;
	this.wysokoscZnacznika = wysokoscZnacznika;
	
	if (this.element.parent() == null){
		return;
	}
	
	var overlayProjection = this.getProjection();
	var pozycjaMapa = overlayProjection.fromLatLngToDivPixel(new google.maps.LatLng(this.pozycja));
		
	this.element.html(dane);
	
	var szerokosc = this.element.outerWidth();
	var wysokosc = this.element.outerHeight();
	
	//this.element.css("width", szerokosc + "px");
	//this.element.css("height", wysokosc + "px");
	
	this.element.css("left", (pozycjaMapa.x - szerokosc/2) + "px");
	this.element.css("top", (pozycjaMapa.y - wysokosc - wysokoscZnacznika - dolnyMarginesDymkow) + "px");
	
	
	this.element.removeClass("ukryj");
};

//------------------------------------------------------------------------------
WarstwaInformacji.prototype.ukryj = function(dane) {
	this.element.addClass("ukryj");
	this.pozycja = null;
};