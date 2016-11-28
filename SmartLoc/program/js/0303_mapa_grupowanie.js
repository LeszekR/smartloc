
WarstwaDanychMarkerow.prototype = new google.maps.OverlayView();
	  
function WarstwaDanychMarkerow(mapa){
	this.ostatniaPozycja = null
	
	this.mapa = mapa;
	this.setMap(mapa);
}

//------------------------------------------------------------------------------
WarstwaDanychMarkerow.prototype.onAdd = function() {
	var div = $(document.createElement("div"));
	div.css("position", "absolute");
	div.css("display", "none");

	this.element = div;

	var panes = this.getPanes();
	panes.floatPane.appendChild($(div).get(0));
};

//------------------------------------------------------------------------------
WarstwaDanychMarkerow.prototype.draw = function() {
	if (this.ostatniaPozycja != null){
		this.pokaz(this.ostatniaPozycja);
	}
};

//------------------------------------------------------------------------------
WarstwaDanychMarkerow.prototype.onRemove = function() {
	this.element.remove();
	this.element = null;
};

//------------------------------------------------------------------------------
WarstwaDanychMarkerow.prototype.pokaz = function(pozycja) {
	var overlayProjection = this.getProjection();

	var pozycjaZnacznika = overlayProjection.fromLatLngToDivPixel(pozycja);

	var div = this.element;
	
	var width = div.outerWidth();
	var height = div.outerHeight();
	
	div.css("left", (pozycjaZnacznika.x - width/2) + "px");
	div.css("top", (pozycjaZnacznika.y - height) - 40 + "px");
	
	$(this.element).css("display", "block");
	
	this.ostatniaPozycja = pozycja;
};

//------------------------------------------------------------------------------
WarstwaDanychMarkerow.prototype.ukryj = function() {
	$(this.element).css("display", "none");
};

//------------------------------------------------------------------------------
WarstwaDanychMarkerow.prototype.pobierzElement = function() {
	return this.element;
};
